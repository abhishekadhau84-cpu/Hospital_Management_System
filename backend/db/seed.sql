USE hms;
INSERT INTO department(name) VALUES ('Emergency'),('Cardiology'),('Maternity'),('Orthopaedics');

INSERT INTO doctor(full_name,specialization,department_id,phone,email) VALUES
 ('Dr. Asha Rao','Emergency Medicine',1,'9000000001','asha.rao@example.org'),
 ('Dr. Rohan Mehta','Cardiologist',2,'9000000002','rohan.mehta@example.org'),
 ('Dr. Neha Kulkarni','Obstetrician',3,'9000000003','neha.kulkarni@example.org'),
 ('Dr. Imran Shaikh','Orthopaedic Surgeon',4,'9000000004','imran.shaikh@example.org');

INSERT INTO patient(mrn,full_name,date_of_birth,gender,phone,blood_group) VALUES
 ('MRN-0001','Sample Patient A','1980-04-12','MALE','9100000001','B+'),
 ('MRN-0002','Sample Patient B','1992-09-30','FEMALE','9100000002','O+'),
 ('MRN-0003','Sample Patient C','1965-01-05','OTHER','9100000003','A-');

INSERT INTO ward(name,department_id,capacity) VALUES ('Emergency',1,6),('Cardiology 4B',2,8),('Maternity',3,6);

INSERT INTO bed(ward_id,label) VALUES
 (1,'ED-01'),(1,'ED-02'),(1,'ED-03'),(1,'ED-04'),(1,'ED-05'),(1,'ED-06'),
 (2,'4B-01'),(2,'4B-02'),(2,'4B-03'),(2,'4B-04'),(2,'4B-05'),(2,'4B-06'),(2,'4B-07'),(2,'4B-08'),
 (3,'MT-01'),(3,'MT-02'),(3,'MT-03'),(3,'MT-04'),(3,'MT-05'),(3,'MT-06');

-- one open admission so the board is not empty
INSERT INTO admission(patient_id,bed_id,doctor_id,diagnosis) VALUES (1,7,2,'Chest pain, observation');
UPDATE bed SET status='OCCUPIED' WHERE id=7;
