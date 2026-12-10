# Wardline Hospital OS: manual

This manual covers running the program, using it, managing the database and fixing common problems.
Everything here uses fictional demo data. Read "Before real patient data" at the end before storing real records.

## 1. What is in the project
```
hospital-management/
  frontend/            The website (plain HTML, CSS, JavaScript). No build step.
    index.html           Landing page
    signup.html          Patient sign up
    login.html           Sign in (patients and staff)
    portal.html          Patient: details, appointments, prescriptions, bills, download record
    patients.html        Staff: patient list, search, register
    patient.html         Staff: one patient (profile, appointments, admissions, notes, prescriptions, bills)
    board.html           Staff: live bed board (admit, discharge, mark clean)
    admin.html           Admin: staff accounts, audit log, archived patients
    account.html         Everyone: change password
    config.js            Address of the API (edit when you deploy)
  backend/             Java 17 + Spring Boot 3 API
    db/schema.sql        Creates all tables
    db/seed.sql          Fictional sample data
    db/upgrade-v2-to-v3.sql  Only for databases from the previous version
  scripts/             backup.sh, restore.sh, reset-db.sh, mysql-shell.sh
  backups/             Where backups are saved
  portfolio/           Separate portfolio website
  docker-compose.yml   Starts MySQL + API + website together
```
How it fits together: the browser loads the website, the website calls the API at `API_BASE`, the API reads and writes MySQL.

## 2. Run it on your computer (easiest: Docker)
1. Install Docker Desktop and start it.
2. Open a terminal in the `hospital-management` folder.
3. Run: `docker compose up --build`
4. Wait for the line "Started HmsApplication" (first time takes a few minutes).
5. Open the website: http://localhost:8081
6. The API is at http://localhost:8080 (try http://localhost:8080/api/auth/me, it should answer 401 without a login).
7. Sign in as admin: **admin@hms.local** / **Admin@123**. Change this password on the Account page straight away.
8. Stop: press Ctrl+C. Start again later with `docker compose up`. Your data stays in a Docker volume called `hmsdata`.
9. Run in the background: `docker compose up -d`. See logs: `docker compose logs -f api`.

### Without Docker
1. Install Java 17, Maven 3.9+ and MySQL 8.
2. In MySQL, run `backend/db/schema.sql`, then `backend/db/seed.sql` (MySQL Workbench: File > Run SQL Script, or `mysql -u root -p < backend/db/schema.sql`).
3. In `backend`, run `mvn spring-boot:run`. If your MySQL user or password is not root/rootpass, set `DB_USER` and `DB_PASSWORD` first
   (Windows PowerShell: `$env:DB_PASSWORD="yourpass"`; macOS/Linux: `export DB_PASSWORD=yourpass`).
4. Serve the website: in `frontend`, run `python3 -m http.server 8081` and open http://localhost:8081.
   (Opening the HTML files by double-click can also work, but a small server is more reliable.)
5. `frontend/config.js` already points to http://localhost:8080.

## 3. Using the program

### Patients
- **Sign up** at signup.html. This creates the account and a patient record with an MRN (medical record number).
- **My care page:** update phone, address, blood group, allergies and emergency contact; book or cancel appointments;
  see prescriptions and bills; download a copy of your record.

### Staff
Staff accounts are created by an admin (admin.html > Create staff account). Roles:

| Can do | Admin | Doctor | Nurse | Reception |
|---|---|---|---|---|
| Search, register, edit patients; open patient details | yes | yes | yes | yes |
| Book appointments, change appointment status | yes | yes | yes | yes |
| Bed board: admit, discharge, mark clean | yes | yes | yes | yes |
| Raise and mark bills paid | yes | yes | yes | yes |
| Read and write clinical notes | yes | yes | yes | no |
| Read prescriptions | yes | yes | yes | no |
| Write prescriptions | yes | yes | no | no |
| Download a patient's full record | yes | yes | no | no |
| Create staff accounts, reset passwords, audit log, archive and restore patients | yes | no | no | no |

### Typical day
1. Reception registers or finds the patient and books the appointment.
2. The doctor opens the patient, adds a note and a prescription, and marks the appointment completed.
3. For an admission: Bed board > pick a free bed > choose patient and doctor > Admit.
4. At discharge: Bed board > pick the occupied bed > Discharge patient. The bed turns amber ("cleaning").
5. After cleaning: pick the amber bed > Mark bed clean. Only then can it be used again.
6. Raise the bill on the patient page and mark it paid when the money arrives.

### Archiving instead of deleting
An admin can archive a patient (with a reason) from the patient page. Archived patients disappear from the list and
cannot be booked or admitted, but their history is kept. Restore them from admin.html. A patient who is currently admitted cannot be archived.

### Audit log
admin.html shows who did what and when: every change, every opening of a patient record, every sign-in and failed sign-in.
Five wrong passwords for one email lock that email for 15 minutes.

## 4. Managing the database

### Connect and look
- Docker: `scripts/mysql-shell.sh` opens a MySQL prompt in the `hms` database.
- Any client (MySQL Workbench, DBeaver): host `localhost`, port `3306`, user `root`, password `rootpass`, database `hms`.
  (With Docker, port 3306 is published only if you add `ports: ["3306:3306"]` under `mysql:` in docker-compose.yml. Do this for local use only.)
- Useful commands inside the prompt:
```
SHOW TABLES;
SELECT id, mrn, full_name, archived FROM patient;
SELECT * FROM v_ward_occupancy;
SELECT created_at, actor, method, path, status FROM audit_log ORDER BY id DESC LIMIT 50;
SELECT email, role FROM app_user;
```

### Tables
| Table | Holds |
|---|---|
| app_user | Logins: email, password hash (never the password), role, link to patient for patient accounts |
| patient | Patient profile, MRN, allergies, archive flag |
| doctor, department | Clinical staff directory and departments |
| appointment | Bookings with start/end time and status |
| ward, bed, admission | Wards, beds with status FREE/OCCUPIED/CLEANING, stays |
| bill | Charges and paid status |
| clinical_note, prescription | Notes and prescriptions |
| audit_log | The audit trail |

Note: the `doctor` table (who can be booked) is separate from login accounts. Add a doctor in `doctor` (via the API
`POST /api/doctors` while signed in, or SQL) and, separately, a login for them in admin.html.

### Backup (do this every day)
- Docker: `scripts/backup.sh` creates `backups/hms-DATE-TIME.sql`.
- Without Docker: `mysqldump -u root -p --single-transaction hms > backups/hms-backup.sql`
- Copy backups to another place (another disk or cloud storage). A backup on the same machine does not survive a failed disk.
- Cloud MySQL (Aiven, Railway, TiDB): turn on the provider's automatic backups as well.

### Restore
- Docker: `scripts/restore.sh backups/hms-2026-12-09-1000.sql` (asks you to type YES; it replaces current data).
- Without Docker: `mysql -u root -p -e "DROP DATABASE hms; CREATE DATABASE hms CHARACTER SET utf8mb4;"` then `mysql -u root -p hms < backups/hms-backup.sql`
- Test a restore on a spare computer from time to time. A backup you have never restored is a guess.

### Start again from scratch
`scripts/reset-db.sh` deletes everything and reloads the sample data. Do not run it on a database with records you need.

### Remove the sample data
Sample patients, doctors and beds are fictional. For your own setup, run these in the MySQL prompt, then add your own wards and beds:
```
SET FOREIGN_KEY_CHECKS=0;
TRUNCATE bill; TRUNCATE admission; TRUNCATE appointment; TRUNCATE prescription; TRUNCATE clinical_note;
TRUNCATE bed; TRUNCATE ward; TRUNCATE doctor; TRUNCATE patient; TRUNCATE audit_log;
SET FOREIGN_KEY_CHECKS=1;
```
(Keep `department` and `app_user` unless you want to rebuild them.) Add wards and beds with INSERT statements like those in seed.sql.

### Upgrading an older database
If you already ran an earlier version of this project (login but no audit log), run `backend/db/upgrade-v2-to-v3.sql` once, then restart the API.

### Changing the structure later
1. Back up first.
2. Write the change as SQL (for example `ALTER TABLE patient ADD COLUMN insurance_no VARCHAR(40);`) and keep it in a new file under `backend/db/`.
3. Add the matching field to the Java class in `backend/src/main/java/com/wardline/hms/model/`.
4. Rebuild: `docker compose up --build`.
Never edit rows by hand in production without a backup.

### Forgot the admin password
- Another admin can reset it in admin.html > Accounts > Reset password.
- If you have no other admin: delete the admin row, set a new password through the environment, restart the API.
  In the MySQL prompt: `DELETE FROM app_user WHERE role='ADMIN';`
  Then in a file named `.env` next to docker-compose.yml write `ADMIN_PASSWORD=ANewStrongPassword1` and run `docker compose up -d api`. A new admin (admin@hms.local) is created on start.

## 5. Settings (environment variables)
| Name | Meaning | Default |
|---|---|---|
| DB_URL, DB_USER, DB_PASSWORD | Database connection | local MySQL, root / rootpass |
| JWT_SECRET | Key that signs logins. 32+ random characters. Changing it signs everyone out. | dev value (change it) |
| ADMIN_EMAIL, ADMIN_PASSWORD | First admin, created only when no admin exists | admin@hms.local / Admin@123 |
| CORS_ORIGINS | Website addresses allowed to call the API, comma separated | `*` (any; set to your site when live) |
| PORT | API port | 8080 |

With Docker, put them in a `.env` file next to docker-compose.yml, one `NAME=value` per line.

## 6. Going live
Order: database, then API, then website.
1. **Database:** create a MySQL database at Aiven, Railway or TiDB Cloud. Run `schema.sql` (remove its first two lines `CREATE DATABASE` and `USE` if the host gives you a database already), then optionally `seed.sql`.
2. **API:** push the folder to GitHub, create a Web Service on Render or Railway with root directory `backend` and the Dockerfile. Set `DB_URL` (like `jdbc:mysql://HOST:PORT/DBNAME?useSSL=true&serverTimezone=UTC`), `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD`, `CORS_ORIGINS`.
3. **Website:** set `window.API_BASE` in `frontend/config.js` to your API address, then upload the `frontend` folder to Netlify (drag onto app.netlify.com/drop).
4. Put the Netlify address into `CORS_ORIGINS` and redeploy the API. Sign in and change the admin password.

## 7. Routine checklist
- Daily: backup, and glance at the audit log for failed sign-ins (status 401 or 429).
- Weekly: copy backups off the machine, remove accounts of people who left.
- Monthly: restore a backup on a spare computer to prove it works; update dependencies.

## 8. Troubleshooting
| Problem | Fix |
|---|---|
| Website says "Cannot reach the server" | The API is not running or `config.js` has the wrong address. Check http://localhost:8080 and `docker compose logs api`. |
| Browser console shows a CORS error | Set `CORS_ORIGINS` to the exact website address (with https://, no trailing slash) and restart the API. |
| API stops with "Access denied for user" | DB_USER or DB_PASSWORD is wrong. |
| API stops with "Unknown database" or "Table doesn't exist" | schema.sql was not run on this database. |
| `docker compose up` fails: port already in use | Another program uses 3306, 8080 or 8081. Stop it or change the left-hand port in docker-compose.yml. |
| Signed out suddenly | The login lasts 12 hours, or JWT_SECRET changed. Sign in again. |
| "Too many wrong passwords" | Wait 15 minutes or restart the API (the counter is in memory). |
| Cannot admit: "Bed is CLEANING" | Mark the bed clean first. |
| "Doctor already has an appointment in that slot" | Pick another time. |
| First start with Docker: API exits because MySQL is not ready | Run `docker compose up -d api` again after MySQL is healthy. |

## 9. API summary
Sign in first (`POST /api/auth/login`) and send `Authorization: Bearer <token>` with every other call.
- Auth: POST /api/auth/register, /login, /change-password; GET /api/auth/me
- Patient self-service: GET/PUT /api/me/patient; GET /api/me/doctors, /appointments, /bills, /prescriptions, /export; POST /api/me/appointments; PATCH /api/me/appointments/{id}/cancel
- Staff: GET/POST/PUT /api/patients; GET /api/patients/{id}/appointments, /admissions, /bills, /notes, /prescriptions, /export; POST /api/patients/{id}/notes, /prescriptions
- Clinic: GET/POST /api/departments, /api/doctors; GET /api/doctors/{id}/schedule?date=YYYY-MM-DD; POST /api/appointments; PATCH /api/appointments/{id}/status?value=COMPLETED
- Wards: GET /api/wards, /wards/occupancy, /wards/{id}/beds; POST /api/admissions; POST /api/admissions/{id}/discharge; POST /api/beds/{id}/clean
- Billing: POST /api/bills; POST /api/bills/{id}/pay
- Admin: GET/POST /api/admin/users; POST /api/admin/users/{id}/reset-password; GET /api/admin/audit; GET /api/admin/patients/archived; POST /api/admin/patients/{id}/archive and /restore

## 10. Before real patient data
This is a learning and demo project. For a real hospital you also need: HTTPS everywhere, a security review, httpOnly-cookie sessions instead of browser storage,
automated tests, monitoring, a written breach plan, and compliance advice for your country (in India, the Digital Personal Data Protection Act, 2023 and its Rules).
