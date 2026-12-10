/* Shared helpers: API calls, login state, nav, DOM builder. */
(function(){
  var H = window.HMS = {};
  var mem = {};
  function get(k){ try{ return localStorage.getItem(k); }catch(e){ return mem[k]||null; } }
  function set(k,v){ try{ localStorage.setItem(k,v); }catch(e){ mem[k]=v; } }
  function del(k){ try{ localStorage.removeItem(k); }catch(e){ delete mem[k]; } }
  H.api = (window.API_BASE||'').replace(/\/$/,'');
  H.token = function(){ return get('hms_token'); };
  H.user = function(){ try{ return JSON.parse(get('hms_user')||'null'); }catch(e){ return null; } };
  H.isStaff = function(u){ u=u||H.user(); return !!u && u.role!=='PATIENT'; };
  H.save = function(res){ set('hms_token',res.token); set('hms_user',JSON.stringify(res.user)); };
  H.logout = function(){ del('hms_token'); del('hms_user'); location.href='login.html'; };
  H.home = function(u){ u=u||H.user(); return !u ? 'login.html' : (u.role==='PATIENT' ? 'portal.html' : 'patients.html'); };

  H.call = function(path,opt){
    opt = opt||{}; var h = {'Content-Type':'application/json'}; var t = H.token();
    if(t && !opt.anon) h.Authorization = 'Bearer '+t;
    return fetch(H.api+path,{method:opt.method||'GET',headers:h,body:opt.body?JSON.stringify(opt.body):undefined}).then(function(r){
      return r.json().catch(function(){ return null; }).then(function(b){
        if(r.status===401 && !opt.anon){ H.logout(); throw new Error('Please sign in again'); }
        if(!r.ok) throw new Error((b&&b.error)||(r.status===403?'You do not have access to this':'Request failed ('+r.status+')'));
        return b;
      });
    },function(){ throw new Error('Cannot reach the server. Check that the API is running.'); });
  };

  /* guard: 'staff' | 'patient' | 'any' */
  H.guard = function(kind){
    var u = H.user();
    if(!u || !H.token()){ location.replace('login.html'); return null; }
    if(kind==='staff' && !H.isStaff(u)){ location.replace('portal.html'); return null; }
    if(kind==='patient' && H.isStaff(u)){ location.replace('patients.html'); return null; }
    return u;
  };

  H.el = function(tag,props,kids){
    var e = document.createElement(tag); props = props||{};
    Object.keys(props).forEach(function(k){
      var v = props[k];
      if(k==='text') e.textContent = v;
      else if(k.indexOf('on')===0) e[k] = v;
      else if(v!==false && v!=null) e.setAttribute(k,v);
    });
    [].concat(kids||[]).forEach(function(c){ if(c==null) return; e.appendChild(typeof c==='string'?document.createTextNode(c):c); });
    return e;
  };
  H.$ = function(id){ return document.getElementById(id); };
  H.show = function(id,text,kind){ var m=H.$(id); if(!m) return; m.className='msg show '+(kind||'err'); m.textContent=text; };
  H.hide = function(id){ var m=H.$(id); if(m) m.className='msg'; };
  H.date = function(s){ if(!s) return '-'; var d=new Date(s); return isNaN(d)?s:d.toLocaleDateString(undefined,{day:'2-digit',month:'short',year:'numeric'}); };
  H.dt = function(s){ if(!s) return '-'; var d=new Date(s); return isNaN(d)?s:d.toLocaleString(undefined,{day:'2-digit',month:'short',year:'numeric',hour:'2-digit',minute:'2-digit'}); };
  H.age = function(s){ var d=new Date(s); if(isNaN(d)) return '-'; var n=new Date(); var a=n.getFullYear()-d.getFullYear(); if(n<new Date(n.getFullYear(),d.getMonth(),d.getDate())) a--; return a; };
  H.money = function(n){ return '₹'+Number(n||0).toLocaleString('en-IN',{minimumFractionDigits:2,maximumFractionDigits:2}); };
  H.tag = function(status){
    var m={SCHEDULED:'',COMPLETED:'g',CANCELLED:'x',NO_SHOW:'w',PENDING:'w',PAID:'',OCCUPIED:'',FREE:'g',CLEANING:'w'};
    return H.el('span',{'class':'tag '+(m[status]||''),text:status.replace('_',' ').toLowerCase()});
  };
  H.table = function(cols,rows,empty){
    if(!rows.length) return H.el('p',{'class':'empty',text:empty||'Nothing here yet.'});
    var head = H.el('tr',{},cols.map(function(c){ return H.el('th',{'class':c.num?'num':'',text:c.h}); }));
    var body = rows.map(function(r){ return H.el('tr',{},cols.map(function(c){ var v=c.f(r); return H.el('td',{'class':c.num?'num':''},[v]); })); });
    return H.el('div',{'class':'scroll'},[H.el('table',{},[H.el('thead',{},[head]),H.el('tbody',{},body)])]);
  };

  H.download = function(name,obj){
    var blob = new Blob([JSON.stringify(obj,null,2)],{type:'application/json'});
    var a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = name; document.body.appendChild(a); a.click();
    setTimeout(function(){ URL.revokeObjectURL(a.href); a.remove(); },500);
  };

  /* nav dock */
  H.nav = function(active){
    var u = H.user(), mark = '<svg viewBox="0 0 24 24" fill="none" stroke="#0c2a2c" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 12h4l2.5-6 4 12 2.5-6H22"/></svg>';
    var d = H.el('nav',{'class':'dock','aria-label':'Main'});
    var m = H.el('a',{'class':'mark',href:'index.html','aria-label':'Wardline home'}); m.innerHTML = mark; d.appendChild(m);
    function link(t,h,key,cls){ d.appendChild(H.el('a',{'class':'it'+(active===key?' on':'')+(cls?' '+cls:''),href:h,text:t})); }
    link('Home','index.html','home');
    if(!u){ link('Sign in','login.html','login'); link('Sign up','signup.html','signup','cta'); }
    else if(H.isStaff(u)){ link('Patients','patients.html','patients'); link('Bed board','board.html','board'); if(u.role==='ADMIN') link('Admin','admin.html','admin'); link('Account','account.html','account'); }
    else { link('My care','portal.html','portal'); link('Account','account.html','account'); }
    if(u){ d.appendChild(H.el('button',{'class':'it',type:'button',text:'Sign out ('+u.fullName.split(' ')[0]+')',onclick:H.logout})); }
    var bar = H.$('nav'); if(bar){ bar.className='bar gut'; bar.appendChild(d); }
  };
})();
