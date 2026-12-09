const $ = id => document.getElementById(id);
const money = n => new Intl.NumberFormat('id-ID',{style:'currency',currency:'IDR',maximumFractionDigits:0}).format(Number(n)||0);
const esc = s => String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const pad = n => String(n).padStart(2,'0');
const dkey = d => { d = new Date(d); return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}`; };
const tkey = d => { d = new Date(d); return `${pad(d.getHours())}:${pad(d.getMinutes())}`; };
const fmtD = d => new Date(String(d).length===10?d+'T00:00':d).toLocaleDateString('id-ID',{day:'2-digit',month:'short',year:'numeric'});
const fmtDT = d => `${fmtD(d)} ${tkey(d)}`;
const dayName = k => new Date(k+'T00:00').toLocaleDateString('id-ID',{weekday:'long'});

// ===== Data =====
const staff = [
  {id:'O01',name:'Budi',password:'owner123',role:'Owner'},
  {id:'AB1',name:'Sari',password:'bisnis123',role:'Admin Bisnis'},
  {id:'AK1',name:'Rina',password:'uang1234',role:'Admin Keuangan'}
];
const defaultData = {
  adminAccounts:staff.map(u=>({...u,active:true})),
  products:[{id:1,name:'Kopi',price:15000,stock:70}],
  employees:[{id:'P01',name:'Andi',phone:'',password:'pegawai1'}],
  schedules:[],      // {id,employeeId,date,start,end}
  transactions:[],   // penjualan
  cash:[],           // {id,type:'in'|'out',purpose,amount,at}
  attendance:[]      // {id,userId,name,date,checkIn,checkOut}
};
function loadData(){
  try{
    const d = {...structuredClone(defaultData),...JSON.parse(localStorage.getItem('mu_data')||'{}')};
    d.adminAccounts = (d.adminAccounts||staff).map(u=>({active:true,...u}));
    d.employees = (d.employees||[]).map(u=>({active:true,...u}));
    if(d.expenses){ d.expenses.forEach((x,i)=>d.cash.push({id:'M'+i,type:'out',purpose:x.description,amount:x.amount,at:x.date})); delete d.expenses; }
    delete d.shifts;
    d.attendance = d.attendance.map(a=>({checkOut:null,...a,checkIn:a.checkIn||a.date,date:dkey(a.date)}));
    return d;
  }catch{ return structuredClone(defaultData); }
}
let data = loadData(), currentUser=null, activePage='dashboard', clockTimer=null;
const save = () => localStorage.setItem('mu_data',JSON.stringify(data));
const accounts = () => [...data.adminAccounts,...data.employees.map(e=>({...e,role:'Pegawai'}))];
const uid = p => p+Date.now().toString(36)+Math.random().toString(36).slice(2,5);
const empName = id => (data.employees.find(e=>e.id===id)||{name:'(dihapus)'}).name;
function showToast(msg){const t=$('toast');t.textContent=msg;t.classList.add('show');setTimeout(()=>t.classList.remove('show'),2300)}

// ===== Login & navigasi =====
const NAV = {
  'Owner':['dashboard','shifts','attreport','reports','profile'],
  'Admin Bisnis':['dashboard','products','employees','accounts','shifts','attreport','profile'],
  'Admin Keuangan':['dashboard','shifts','transactions','finance','reports','profile'],
  'Pegawai':['dashboard','shifts','attendance','profile']
};
function login(e){
  e.preventDefault();
  const user = accounts().find(a=>a.active!==false&&a.id===$('loginId').value.trim()&&a.password===$('loginPassword').value);
  if(!user){$('loginError').textContent='ID atau password tidak sesuai.';return}
  currentUser=user;$('loginError').textContent='';
  $('loginView').classList.add('hidden');$('appView').classList.remove('hidden');
  $('sidebarName').textContent=$('topName').textContent=user.name;
  $('sidebarRole').textContent=$('topRole').textContent=user.role;
  $('userAvatar').textContent=user.name[0];
  const allowed=NAV[user.role];
  document.querySelectorAll('.nav-link').forEach(b=>{b.classList.toggle('hidden',!allowed.includes(b.dataset.page));b.classList.toggle('active',b.dataset.page===allowed[0])});
  activePage=allowed[0];render();
}
function logout(){clearInterval(clockTimer);$('appView').classList.add('hidden');$('loginView').classList.remove('hidden');$('loginForm').reset();currentUser=null}
$('loginForm').addEventListener('submit',login);$('logoutBtn').addEventListener('click',logout);
$('navMenu').addEventListener('click',e=>{const b=e.target.closest('[data-page]');if(!b||b.classList.contains('hidden'))return;activePage=b.dataset.page;document.querySelectorAll('.nav-link').forEach(x=>x.classList.toggle('active',x===b));render()});

const TITLES={dashboard:'Dashboard',products:'Produk & Stok',employees:'Manajemen Pegawai',accounts:'Kontrol Akun',shifts:'Jadwal Shift',transactions:'Transaksi',finance:'Keuangan',attendance:'Absensi',attreport:'Laporan Absensi',reports:'Laporan',profile:'Ubah Profil'};
const PAGES=()=>({dashboard:renderDashboard,products:renderProducts,employees:renderEmployees,accounts:renderAccounts,shifts:renderShifts,transactions:renderTransactions,finance:renderFinance,attendance:renderAttendance,attreport:renderAttReport,reports:renderReports,profile:renderProfile});
function render(){clearInterval(clockTimer);$('pageTitle').textContent=TITLES[activePage];$('content').innerHTML='';$('content').onclick=null;(PAGES()[activePage]||renderDashboard)()}

// ===== Komponen UI =====
const stat=(label,value,icon,sub='Data terbaru')=>`<div class="stat"><div class="stat-head"><span>${label}</span><span class="stat-icon">${icon}</span></div><strong>${value}</strong><small>${sub}</small></div>`;
const table=(headers,rows,empty='Belum ada data')=>`<div class="table-wrap"><table><thead><tr>${headers.map(h=>`<th>${h}</th>`).join('')}</tr></thead><tbody>${rows.length?rows.join(''):`<tr><td colspan="${headers.length}" class="empty">${empty}</td></tr>`}</tbody></table></div>`;
const actions=(edit,del,id)=>`<td><div class="row-actions"><button class="btn-sm" data-act="${edit}" data-id="${esc(id)}">Ubah</button><button class="btn-sm danger" data-act="${del}" data-id="${esc(id)}">Hapus</button></div></td>`;
function onActions(map){$('content').onclick=e=>{const b=e.target.closest('[data-act]');if(b&&map[b.dataset.act])map[b.dataset.act](b.dataset.id)}}

// ===== Keuangan (helper) =====
const salesLedger = () => data.transactions.map(t=>({id:t.id,type:'in',purpose:`Penjualan ${t.productName} × ${t.qty}`,amount:t.total,at:t.date,src:'Penjualan'}));
const ledger = () => [...salesLedger(),...data.cash.map(c=>({...c,src:'Kas manual'}))].sort((a,b)=>new Date(b.at)-new Date(a.at));
const sum = (list,type) => list.filter(x=>x.type===type).reduce((s,x)=>s+x.amount,0);
const typeTag = x => `<span class="status ${x.type==='out'?'exp':''}">${x.type==='out'?'Pengeluaran':'Pemasukan'}</span>`;
const amt = x => `<td class="money">${x.type==='out'?'−':'+'}${money(x.amount)}</td>`;

// ===== Dashboard =====
function renderDashboard(){
  const L=ledger(),stock=data.products.reduce((s,p)=>s+p.stock,0),today=dkey(new Date());
  $('content').innerHTML=`<div class="welcome"><div><h3>Selamat datang, ${esc(currentUser.name)} 👋</h3><p>Ringkasan aktivitas usaha kuliner.</p></div></div>
  <div class="stats">${stat('Total Pemasukan',money(sum(L,'in')),'↗','Penjualan + kas masuk')}${stat('Total Pengeluaran',money(sum(L,'out')),'↘','Kas keluar')}${stat('Total Stok',stock,'▤',data.products.length+' jenis produk')}${stat('Shift Hari Ini',data.schedules.filter(s=>s.date===today).length,'◷',data.employees.length+' pegawai')}</div>
  <div class="dashboard-grid"><section class="panel"><div class="panel-title"><h3>Arus Kas Terbaru</h3><span>${L.length} catatan</span></div>${table(['Waktu','Keperluan','Jumlah'],L.slice(0,5).map(x=>`<tr><td>${fmtDT(x.at)}</td><td>${esc(x.purpose)}</td>${amt(x)}</tr>`))}</section>
  <section class="panel"><div class="panel-title"><h3>Ringkasan Stok</h3><span>Produk</span></div>${table(['Nama Produk','Harga','Stok','Status'],data.products.slice(0,5).map(p=>productRow(p,false)))}</section></div>`;
}


// ===== Profil pengguna =====
function renderProfile(){
  const emp=data.employees.find(x=>x.id===currentUser.id);
  $('content').innerHTML=`<section class="panel form-panel"><h3>Informasi Akun</h3><form id="profileForm"><div class="form-grid">
  <label class="field">ID Pengguna<input value="${esc(currentUser.id)}" disabled></label>
  <label class="field">Nama<input name="name" required value="${esc(currentUser.name)}"></label>
  <label class="field">Peran<input value="${esc(currentUser.role)}" disabled></label>
  ${emp?`<label class="field">Nomor HP<input name="phone" value="${esc(emp.phone||'')}"></label>`:''}
  <label class="field">Password baru<input name="password" type="password" minlength="6" placeholder="Kosongkan jika tidak diubah"></label>
  </div><p class="muted">ID dan peran akun tidak dapat diubah melalui halaman profil.</p><div class="form-actions"><button class="primary">Simpan Perubahan</button></div></form></section>`;
  $('profileForm').onsubmit=e=>{e.preventDefault();const f=new FormData(e.target),name=f.get('name').trim(),password=f.get('password');
    if(!name){showToast('Nama wajib diisi');return}if(password&&password.length<6){showToast('Password minimal 6 karakter');return}
    if(emp){emp.name=name;emp.phone=(f.get('phone')||'').trim();if(password)emp.password=password}
    else{const u=data.adminAccounts.find(x=>x.id===currentUser.id);u.name=name;if(password)u.password=password}
    currentUser.name=name;currentUser.password=password||currentUser.password;if(emp)currentUser.phone=emp.phone;
    $('sidebarName').textContent=$('topName').textContent=name;$('userAvatar').textContent=name[0].toUpperCase();save();showToast('Profil berhasil diperbarui');render();
  };
}

// ===== Kontrol akun oleh Admin Bisnis =====
function renderAccounts(){
  if(currentUser.role!=='Admin Bisnis')return;
  const all=accounts();
  $('content').innerHTML=`<div class="toolbar"><div><h3>Kontrol Akun Pengguna</h3><p class="muted">Admin Bisnis dapat mengubah nama, password, dan status aktif akun. ID dan peran tetap.</p></div></div>
  <section class="panel"><div class="table-wrap"><table><thead><tr><th>ID</th><th>Nama</th><th>Peran</th><th>Status</th><th>Aksi</th></tr></thead><tbody>
  ${all.map(a=>`<tr><td><b>${esc(a.id)}</b></td><td>${esc(a.name)}</td><td>${esc(a.role)}</td><td><span class="status ${a.active===false?'out':''}">${a.active===false?'Nonaktif':'Aktif'}</span></td><td>${a.id===currentUser.id?'<span class="muted">Ubah melalui Profil</span>':`<button class="btn-sm" data-act="editAccount" data-id="${esc(a.id)}">Kelola akun</button>`}</td></tr>`).join('')}
  </tbody></table></div></section>
  <section class="panel form-panel hidden" id="accountPanel" style="margin-top:18px"><h3>Ubah Akun</h3><form id="accountForm"><input type="hidden" name="id"><div class="form-grid">
  <label class="field">ID<input name="idView" disabled></label><label class="field">Nama<input name="name" required></label>
  <label class="field">Peran<input name="role" disabled></label><label class="field">Password baru<input name="password" type="password" minlength="6" placeholder="Kosongkan jika tidak diubah"></label>
  <label class="field">Status akun<select name="active"><option value="true">Aktif</option><option value="false">Nonaktif</option></select></label>
  </div><div class="form-actions"><button class="primary">Simpan Perubahan Akun</button></div></form></section>`;
  const panel=$('accountPanel'),form=$('accountForm');
  onActions({editAccount:id=>{const a=accounts().find(x=>x.id===id);form.elements.namedItem('id').value=a.id;form.elements.namedItem('idView').value=a.id;form.elements.namedItem('name').value=a.name;form.elements.namedItem('role').value=a.role;form.elements.namedItem('password').value='';form.elements.namedItem('active').value=String(a.active!==false);panel.classList.remove('hidden');panel.scrollIntoView({behavior:'smooth'})}});
  form.onsubmit=e=>{e.preventDefault();const f=new FormData(form),id=f.get('id'),a=data.adminAccounts.find(x=>x.id===id)||data.employees.find(x=>x.id===id);
    if(!a)return;const name=f.get('name').trim(),password=f.get('password');
    if(!name){showToast('Nama wajib diisi');return}if(password&&password.length<6){showToast('Password minimal 6 karakter');return}
    a.name=name;a.active=f.get('active')==='true';if(password)a.password=password;save();render();showToast('Akun berhasil diperbarui');
  };
}

// ===== Produk: tambah, ubah, hapus, stok =====
const stockStatus=p=>`<span class="status ${p.stock===0?'out':p.stock<10?'low':''}">${p.stock===0?'Habis':p.stock<10?'Menipis':'Tersedia'}</span>`;
const productRow=(p,manage)=>`<tr><td><b>${esc(p.name)}</b></td><td class="money">${money(p.price)}</td><td>${p.stock}</td><td>${stockStatus(p)}</td>${manage?actions('editProduct','delProduct',p.id):''}</tr>`;
function renderProducts(){
  const m=currentUser.role==='Admin Bisnis';
  $('content').innerHTML=`<div class="toolbar"><h3>Daftar Produk</h3>${m?'<button class="primary" id="addProductBtn">＋ Tambah Produk</button>':''}</div>
  ${m?`<section class="panel form-panel hidden" id="productFormPanel"><h3 id="productFormTitle">Tambah Produk Baru</h3><form id="productForm"><input type="hidden" name="pid"><div class="form-grid"><label class="field">Nama produk<input name="name" required></label><label class="field">Harga (Rp)<input name="price" type="number" min="0" required></label><label class="field">Stok<input name="stock" type="number" min="0" required></label></div><div class="form-actions"><button class="primary">Simpan Produk</button></div></form></section>`:''}
  <section class="panel">${table(['Nama Produk','Harga','Stok','Status',...(m?['Aksi']:[])],data.products.map(p=>productRow(p,m)))}</section>
  ${m?`<section class="panel form-panel" style="margin-top:18px"><h3>Penyesuaian Stok</h3><form id="stockForm" class="inline-form"><label class="field">Produk<select name="productId" required>${data.products.map(p=>`<option value="${p.id}">${esc(p.name)}</option>`).join('')}</select></label><label class="field">Jumlah perubahan<input name="amount" type="number" required placeholder="+10 atau -3"></label><button class="primary">Perbarui Stok</button></form></section>`:''}`;
  if(!m)return;
  const panel=$('productFormPanel'),form=$('productForm');
  $('addProductBtn').onclick=()=>{form.reset();form.pid.value='';$('productFormTitle').textContent='Tambah Produk Baru';panel.classList.toggle('hidden')};
  onActions({
    editProduct:id=>{const p=data.products.find(x=>x.id==id);form.pid.value=p.id;form.name.value=p.name;form.price.value=p.price;form.stock.value=p.stock;$('productFormTitle').textContent='Ubah Produk';panel.classList.remove('hidden');panel.scrollIntoView({behavior:'smooth'})},
    delProduct:id=>{const p=data.products.find(x=>x.id==id);if(confirm(`Hapus produk "${p.name}"?`)){data.products=data.products.filter(x=>x.id!=id);save();render();showToast('Produk dihapus')}}
  });
  form.onsubmit=e=>{e.preventDefault();const f=new FormData(form),pid=f.get('pid'),v={name:f.get('name').trim(),price:+f.get('price'),stock:+f.get('stock')};
    if(pid){Object.assign(data.products.find(x=>x.id==pid),v);showToast('Produk diperbarui')}else{data.products.push({id:Date.now(),...v});showToast('Produk ditambahkan')}save();render()};
  $('stockForm').onsubmit=e=>{e.preventDefault();const f=new FormData(e.target),p=data.products.find(x=>x.id==f.get('productId')),n=+f.get('amount');if(!p)return;if(p.stock+n<0){showToast('Stok tidak boleh kurang dari 0');return}p.stock+=n;save();render();showToast('Stok diperbarui')};
}

// ===== Manajemen Pegawai (CRUD) =====
function renderEmployees(){
  if(currentUser.role!=='Admin Bisnis')return;
  $('content').innerHTML=`<div class="toolbar"><h3>Data Pegawai</h3><button class="primary" id="addEmpBtn">＋ Tambah Pegawai</button></div>
  <section class="panel form-panel hidden" id="empPanel"><h3 id="empTitle">Tambah Pegawai</h3><form id="empForm"><input type="hidden" name="orig"><div class="form-grid"><label class="field">ID Pegawai<input name="id" required placeholder="P02"></label><label class="field">Nama<input name="name" required></label><label class="field">No. HP<input name="phone"></label><label class="field">Password<input name="password" required minlength="6"></label></div><div class="form-actions"><button class="primary">Simpan Pegawai</button></div></form></section>
  <section class="panel">${table(['ID','Nama','No. HP','Aksi'],data.employees.map(p=>`<tr><td><b>${esc(p.id)}</b></td><td>${esc(p.name)}</td><td>${esc(p.phone||'-')}</td>${actions('editEmp','delEmp',p.id)}</tr>`))}</section>`;
  const panel=$('empPanel'),form=$('empForm');
  $('addEmpBtn').onclick=()=>{form.reset();form.orig.value='';$('empTitle').textContent='Tambah Pegawai';panel.classList.toggle('hidden')};
  onActions({
    editEmp:id=>{const p=data.employees.find(x=>x.id===id);form.orig.value=p.id;form.id.value=p.id;form.name.value=p.name;form.phone.value=p.phone||'';form.password.value=p.password;$('empTitle').textContent='Ubah Pegawai';panel.classList.remove('hidden');panel.scrollIntoView({behavior:'smooth'})},
    delEmp:id=>{if(confirm(`Hapus pegawai ${empName(id)}? Jadwal shiftnya ikut dihapus.`)){data.employees=data.employees.filter(x=>x.id!==id);data.schedules=data.schedules.filter(s=>s.employeeId!==id);save();render();showToast('Pegawai dihapus')}}
  });
  form.onsubmit=e=>{e.preventDefault();const f=new FormData(form),orig=f.get('orig'),id=f.get('id').trim();
    if(accounts().some(a=>a.id===id&&a.id!==orig)){showToast('ID sudah digunakan');return}
    const v={id,name:f.get('name').trim(),phone:f.get('phone').trim(),password:f.get('password')};
    if(orig){const i=data.employees.findIndex(x=>x.id===orig);data.employees[i]=v;if(orig!==id){data.schedules.forEach(s=>{if(s.employeeId===orig)s.employeeId=id});data.attendance.forEach(a=>{if(a.userId===orig)a.userId=id})}showToast('Data pegawai diperbarui')}
    else{data.employees.push(v);showToast('Pegawai ditambahkan')}save();render()};
}

// ===== Manajemen & tampilan shift =====
let shiftFilter={from:dkey(new Date()),to:'',emp:''};
function renderShifts(){
  const m=currentUser.role==='Admin Bisnis',me=currentUser.role==='Pegawai'?currentUser.id:null;
  const list=data.schedules.filter(s=>(!shiftFilter.from||s.date>=shiftFilter.from)&&(!shiftFilter.to||s.date<=shiftFilter.to)&&(!shiftFilter.emp||s.employeeId===shiftFilter.emp)).sort((a,b)=>(a.date+a.start).localeCompare(b.date+b.start));
  const empOpts=sel=>data.employees.map(e=>`<option value="${esc(e.id)}" ${e.id===sel?'selected':''}>${esc(e.name)} (${esc(e.id)})</option>`).join('');
  const dur=s=>{const [a,b]=[s.start,s.end].map(t=>{const [h,mi]=t.split(':');return +h*60+ +mi});let d=b-a;if(d<=0)d+=1440;return `${Math.floor(d/60)}j ${d%60}m`};
  const days=new Set(list.map(s=>s.date)).size;
  $('content').innerHTML=`<div class="toolbar"><h3>Jadwal Shift Lengkap</h3></div>
  ${m?`<section class="panel form-panel"><h3 id="shiftTitle">Input Shift Pegawai</h3><form id="shiftForm"><input type="hidden" name="sid"><div class="form-grid"><label class="field">Pegawai<select name="employeeId" required>${empOpts()}</select></label><label class="field">Tanggal<input name="date" type="date" required value="${dkey(new Date())}"></label><span></span><label class="field">Jam mulai<input name="start" type="time" required value="08:00"></label><label class="field">Jam selesai<input name="end" type="time" required value="16:00"></label></div><div class="form-actions"><button class="primary">Simpan Shift</button></div></form></section>`:''}
  <section class="panel form-panel"><form id="shiftFilterForm" class="filter-bar"><label class="field">Dari<input type="date" name="from" value="${shiftFilter.from}"></label><label class="field">Sampai<input type="date" name="to" value="${shiftFilter.to}"></label><label class="field">Pegawai<select name="emp"><option value="">Semua pegawai</option>${empOpts(shiftFilter.emp)}</select></label><button class="primary">Terapkan</button><button class="btn-sm" type="button" id="allShift">Tampilkan semua</button></form></section>
  <section class="panel"><div class="panel-title"><h3>Daftar Shift</h3><span>${list.length} shift · ${days} hari${me?' · baris hijau = shift Anda':''}</span></div>
  ${table(['Tanggal','Hari','Pegawai','Mulai','Selesai','Durasi',...(m?['Aksi']:[])],list.map(s=>`<tr class="${s.employeeId===me?'mine':''}"><td>${fmtD(s.date)}</td><td>${dayName(s.date)}</td><td><b>${esc(empName(s.employeeId))}</b></td><td>${s.start}</td><td>${s.end}</td><td>${dur(s)}</td>${m?actions('editShift','delShift',s.id):''}</tr>`),'Tidak ada shift pada periode ini')}</section>`;
  $('shiftFilterForm').onsubmit=e=>{e.preventDefault();const f=new FormData(e.target);shiftFilter={from:f.get('from'),to:f.get('to'),emp:f.get('emp')};render()};
  $('allShift').onclick=()=>{shiftFilter={from:'',to:'',emp:''};render()};
  if(!m)return;
  const form=$('shiftForm');
  onActions({
    editShift:id=>{const s=data.schedules.find(x=>x.id===id);form.sid.value=s.id;form.employeeId.value=s.employeeId;form.date.value=s.date;form.start.value=s.start;form.end.value=s.end;$('shiftTitle').textContent='Ubah Shift';form.scrollIntoView({behavior:'smooth'})},
    delShift:id=>{if(confirm('Hapus shift ini?')){data.schedules=data.schedules.filter(x=>x.id!==id);save();render();showToast('Shift dihapus')}}
  });
  form.onsubmit=e=>{e.preventDefault();const f=new FormData(form),sid=f.get('sid'),v={employeeId:f.get('employeeId'),date:f.get('date'),start:f.get('start'),end:f.get('end')};
    if(!v.employeeId){showToast('Tambahkan pegawai terlebih dahulu');return}
    if(v.start===v.end){showToast('Jam mulai dan selesai tidak boleh sama');return}
    if(data.schedules.some(s=>s.id!==sid&&s.employeeId===v.employeeId&&s.date===v.date&&v.start<s.end&&s.start<v.end)){showToast('Shift bentrok dengan shift lain pegawai ini');return}
    if(sid)Object.assign(data.schedules.find(x=>x.id===sid),v);else data.schedules.push({id:uid('S'),...v});
    save();render();showToast('Shift disimpan')};
}

// ===== Transaksi penjualan =====
function renderTransactions(){
  if(currentUser.role!=='Admin Keuangan')return;
  const opts=data.products.map(p=>`<option value="${p.id}">${esc(p.name)} (stok ${p.stock})</option>`).join('');
  $('content').innerHTML=`<div class="toolbar"><h3>Catat Penjualan</h3></div><section class="panel form-panel"><h3>Transaksi Baru</h3><form id="transactionForm"><div class="form-grid"><label class="field">ID Transaksi<input name="id" required placeholder="T002"></label><label class="field">Produk<select name="productId" required>${opts}</select></label><label class="field">Jumlah<input name="qty" type="number" min="1" required></label></div><div class="form-actions"><button class="primary">Simpan Transaksi</button></div></form></section>
  <section class="panel"><div class="panel-title"><h3>Riwayat Penjualan</h3></div>${table(['ID Transaksi','Waktu','Item','Total'],data.transactions.slice().reverse().map(t=>`<tr><td>${esc(t.id)}</td><td>${fmtDT(t.date)}</td><td>${esc(t.productName)} × ${t.qty}</td><td class="money">${money(t.total)}</td></tr>`))}</section>`;
  $('transactionForm').onsubmit=e=>{e.preventDefault();const f=new FormData(e.target),id=f.get('id').trim(),p=data.products.find(x=>x.id==f.get('productId')),qty=+f.get('qty');
    if(data.transactions.some(t=>t.id===id)){showToast('ID transaksi sudah digunakan');return}
    if(!p||p.stock<qty){showToast('Stok produk tidak mencukupi');return}
    p.stock-=qty;data.transactions.push({id,date:new Date().toISOString(),productId:p.id,productName:p.name,qty,total:p.price*qty});save();render();showToast('Transaksi disimpan')};
}

// ===== Keuangan: pemasukan & pengeluaran =====
function renderFinance(){
  if(currentUser.role!=='Admin Keuangan')return;
  const L=ledger(),now=new Date(),local=`${dkey(now)}T${tkey(now)}`;
  $('content').innerHTML=`<div class="stats">${stat('Pemasukan',money(sum(L,'in')),'↗','Penjualan + kas masuk')}${stat('Pengeluaran',money(sum(L,'out')),'↘')}${stat('Saldo',money(sum(L,'in')-sum(L,'out')),'◉')}</div>
  <section class="panel form-panel"><h3>Catat Pemasukan / Pengeluaran</h3><form id="cashForm"><div class="form-grid"><label class="field">Jenis<select name="type"><option value="in">Pemasukan</option><option value="out">Pengeluaran</option></select></label><label class="field">Keperluan<input name="purpose" required placeholder="Contoh: pembelian bahan baku"></label><label class="field">Jumlah (Rp)<input name="amount" type="number" min="1" required></label><label class="field">Tanggal & waktu<input name="at" type="datetime-local" required value="${local}"></label></div><div class="form-actions"><button class="primary">Simpan Catatan</button></div></form></section>
  <section class="panel"><div class="panel-title"><h3>Riwayat Arus Kas</h3><span>${L.length} catatan</span></div>${table(['Tanggal & Waktu','Jenis','Keperluan','Sumber','Jumlah','Aksi'],L.map(x=>`<tr><td>${fmtDT(x.at)}</td><td>${typeTag(x)}</td><td>${esc(x.purpose)}</td><td>${x.src}</td>${amt(x)}<td>${x.src==='Kas manual'?`<button class="btn-sm danger" data-act="delCash" data-id="${esc(x.id)}">Hapus</button>`:'-'}</td></tr>`))}</section>`;
  onActions({delCash:id=>{if(confirm('Hapus catatan ini?')){data.cash=data.cash.filter(c=>c.id!==id);save();render()}}});
  $('cashForm').onsubmit=e=>{e.preventDefault();const f=new FormData(e.target);data.cash.push({id:uid('C'),type:f.get('type'),purpose:f.get('purpose').trim(),amount:+f.get('amount'),at:new Date(f.get('at')).toISOString()});save();render();showToast('Catatan tersimpan')};
}

// ===== Absensi realtime (check-in / check-out) =====
function renderAttendance(){
  if(currentUser.role!=='Pegawai')return;
  const mine=data.attendance.filter(a=>a.userId===currentUser.id),today=dkey(new Date()),now=new Date();
  const rec=mine.find(a=>a.date===today);
  const shift=data.schedules.filter(s=>s.employeeId===currentUser.id&&s.date===today).sort((a,b)=>a.start.localeCompare(b.start))[0];
  const shiftEnd=shift?new Date(`${shift.date}T${shift.end}:00`):null;
  if(shift&&shift.end<=shift.start)shiftEnd.setDate(shiftEnd.getDate()+1);
  const isShiftEnded=s=>{const end=new Date(`${s.date}T${s.end}:00`);if(s.end<=s.start)end.setDate(end.getDate()+1);return now>=end};
  const shiftExpired=!!(shiftEnd&&now>=shiftEnd&&!rec);
  const dur=a=>{if(!a.checkOut||!a.checkIn)return '-';const m=Math.round((new Date(a.checkOut)-new Date(a.checkIn))/60000);return `${Math.floor(m/60)}j ${m%60}m`};
  const history=[
    ...mine.map(a=>({...a,status:a.checkOut?'Selesai':'Sedang bekerja'})),
    ...data.schedules.filter(s=>s.employeeId===currentUser.id&&s.date<=today&&isShiftEnded(s)&&
      !mine.some(a=>a.date===s.date)).map(s=>({date:s.date,checkIn:null,checkOut:null,status:'Tidak hadir',start:s.start,end:s.end}))
  ].sort((a,b)=>b.date.localeCompare(a.date));
  const state=rec?(rec.checkOut?`Selesai · pulang ${tkey(rec.checkOut)}`:`Bekerja sejak ${tkey(rec.checkIn)}`):(shiftExpired?'Tidak hadir · shift telah selesai':'Belum check-in');
  $('content').innerHTML=`<section class="panel clock-box"><div class="clock" id="clock"></div><p id="clockDate"></p>
  ${shift?`<p>Shift hari ini: <b>${shift.start}–${shift.end}</b></p>`:'<p class="muted">Tidak ada shift terjadwal hari ini.</p>'}
  <p><b>Status:</b> <span class="status ${shiftExpired?'out':rec?'':'open'}">${state}</span></p>
  <button class="primary" id="inBtn" ${rec||shiftExpired?'disabled':''}>✓ Check-in</button>
  <button class="primary out" id="outBtn" ${!rec||rec.checkOut?'disabled':''}>⏻ Check-out</button></section>
  <section class="panel" style="margin-top:18px"><div class="panel-title"><h3>Riwayat Absensi</h3><span>${history.length} catatan shift</span></div>${table(['Tanggal','Check-in','Check-out','Durasi','Status'],history.map(a=>`<tr><td>${fmtD(a.date)}</td><td>${a.checkIn?tkey(a.checkIn):'-'}</td><td>${a.checkOut?tkey(a.checkOut):'-'}</td><td>${dur(a)}</td><td><span class="status ${a.status==='Tidak hadir'?'out':a.checkOut?'':'open'}">${a.status}</span></td></tr>`))}</section>`;
  const tick=()=>{const n=new Date();$('clock').textContent=n.toLocaleTimeString('id-ID',{hour12:false});$('clockDate').textContent=n.toLocaleDateString('id-ID',{weekday:'long',day:'numeric',month:'long',year:'numeric'})};
  tick();clockTimer=setInterval(tick,1000);
  $('inBtn').onclick=()=>{const at=new Date(),activeShift=data.schedules.find(s=>s.employeeId===currentUser.id&&s.date===dkey(at));if(activeShift){let end=new Date(`${activeShift.date}T${activeShift.end}:00`);if(activeShift.end<=activeShift.start)end.setDate(end.getDate()+1);if(at>=end){showToast('Shift sudah selesai. Status Anda Tidak hadir.');render();return}}
    data.attendance.push({id:uid('A'),userId:currentUser.id,name:currentUser.name,date:today,checkIn:at.toISOString(),checkOut:null});save();render();showToast('Check-in berhasil')};
  $('outBtn').onclick=()=>{rec.checkOut=new Date().toISOString();save();render();showToast('Check-out berhasil')};
}

// ===== Laporan dengan filter periode =====
const monthStart=()=>{const d=new Date();return dkey(new Date(d.getFullYear(),d.getMonth(),1))};
let rp={from:monthStart(),to:dkey(new Date())};
function renderReports(){
  if(currentUser.role!=='Owner'&&currentUser.role!=='Admin Keuangan')return;
  const inRange=x=>(!rp.from||dkey(x.at)>=rp.from)&&(!rp.to||dkey(x.at)<=rp.to);
  const L=ledger().filter(inRange),S=data.transactions.filter(t=>inRange({at:t.date}));
  const days={};L.forEach(x=>{const k=dkey(x.at);days[k]=days[k]||{in:0,out:0,n:0};days[k][x.type]+=x.amount;days[k].n++});
  const keys=Object.keys(days).sort(),inc=sum(L,'in'),out=sum(L,'out');
  const period=rp.from||rp.to?`${rp.from?fmtD(rp.from):'awal'} – ${rp.to?fmtD(rp.to):'sekarang'}`:'Semua periode';
  const preset=(l,f,t)=>`<button type="button" class="btn-sm" data-act="preset" data-id="${f}|${t}">${l}</button>`;
  const back=n=>{const x=new Date();x.setDate(x.getDate()-n);return dkey(x)},td=dkey(new Date());
  $('content').innerHTML=`<div class="toolbar"><h3>Laporan Keuangan</h3></div>
  <section class="panel form-panel"><form id="rpForm" class="filter-bar"><label class="field">Dari tanggal<input type="date" name="from" value="${rp.from}"></label><label class="field">Sampai tanggal<input type="date" name="to" value="${rp.to}"></label><button class="primary">Terapkan Filter</button></form><div class="presets">${preset('Hari ini',td,td)}${preset('7 hari',back(6),td)}${preset('Bulan ini',monthStart(),td)}${preset('Semua','','')}</div></section>
  <div class="stats">${stat('Pemasukan',money(inc),'↗',period)}${stat('Pengeluaran',money(out),'↘',period)}${stat('Saldo Periode',money(inc-out),'◉',period)}${stat('Transaksi Penjualan',S.length,'▤',money(S.reduce((s,t)=>s+t.total,0)))}</div>
  <section class="panel"><div class="panel-title"><h3>Tracking per Hari</h3><span>${period}</span></div>${table(['Tanggal','Hari','Catatan','Pemasukan','Pengeluaran','Saldo'],keys.map(k=>`<tr><td>${fmtD(k)}</td><td>${dayName(k)}</td><td>${days[k].n}</td><td class="money">${money(days[k].in)}</td><td class="money">${money(days[k].out)}</td><td class="money">${money(days[k].in-days[k].out)}</td></tr>`),'Tidak ada data pada periode ini')}</section>
  <section class="panel" style="margin-top:18px"><div class="panel-title"><h3>Rincian Pemasukan & Pengeluaran</h3><span>${L.length} catatan</span></div>${table(['Tanggal & Waktu','Jenis','Keperluan','Sumber','Jumlah'],L.map(x=>`<tr><td>${fmtDT(x.at)}</td><td>${typeTag(x)}</td><td>${esc(x.purpose)}</td><td>${x.src}</td>${amt(x)}</tr>`))}
  <div class="report-total"><div><span class="muted">Total Pemasukan</span><br><strong>${money(inc)}</strong></div><div><span class="muted">Total Pengeluaran</span><br><strong>${money(out)}</strong></div><div><span class="muted">Saldo Bersih</span><br><strong>${money(inc-out)}</strong></div></div></section>`;
  $('rpForm').onsubmit=e=>{e.preventDefault();const f=new FormData(e.target),a=f.get('from'),b=f.get('to');if(a&&b&&a>b){showToast('Tanggal awal melebihi tanggal akhir');return}rp={from:a,to:b};render()};
  onActions({preset:v=>{const [a,b]=v.split('|');rp={from:a,to:b};render()}});
}

// ===== Laporan absensi pegawai (Owner & Admin Bisnis) =====
let arp={from:monthStart(),to:dkey(new Date()),emp:''};
const mins=t=>{const [h,m]=t.split(':');return +h*60+ +m};
const hm=m=>`${Math.floor(m/60)}j ${m%60}m`;
function renderAttReport(){
  if(currentUser.role!=='Owner'&&currentUser.role!=='Admin Bisnis')return;
  const now=new Date(),today=dkey(now),inR=d=>(!arp.from||d>=arp.from)&&(!arp.to||d<=arp.to),rows=[];
  const shiftEnded=s=>{const end=new Date(`${s.date}T${s.end}:00`);if(s.end<=s.start)end.setDate(end.getDate()+1);return now>=end};
  const firstShift=(id,date)=>data.schedules.filter(s=>s.employeeId===id&&s.date===date).sort((a,b)=>a.start.localeCompare(b.start))[0];
  data.attendance.filter(a=>inR(a.date)&&(!arp.emp||a.userId===arp.emp)).forEach(a=>{
    const sc=firstShift(a.userId,a.date),late=sc?mins(tkey(a.checkIn))-mins(sc.start):0;
    rows.push({date:a.date,name:empName(a.userId)==='(dihapus)'?a.name:empName(a.userId),sc,a,st:!sc?'Tanpa shift':late>5?`Terlambat ${late} m`:'Tepat waktu',cls:!sc?'open':late>5?'low':''});
  });
  data.schedules.filter(s=>inR(s.date)&&(!arp.emp||s.employeeId===arp.emp)&&shiftEnded(s)&&!data.attendance.some(a=>a.userId===s.employeeId&&a.date===s.date))
    .forEach(s=>rows.push({date:s.date,name:empName(s.employeeId),sc:s,a:null,st:'Tidak hadir',cls:'out'}));
  rows.sort((x,y)=>y.date.localeCompare(x.date)||x.name.localeCompare(y.name));
  const hadir=rows.filter(r=>r.a).length,telat=rows.filter(r=>r.cls==='low').length,absen=rows.filter(r=>r.cls==='out').length;
  const work=rows.reduce((s,r)=>s+(r.a&&r.a.checkOut?Math.round((new Date(r.a.checkOut)-new Date(r.a.checkIn))/60000):0),0);
  const per={};rows.forEach(r=>{const p=per[r.name]=per[r.name]||{h:0,l:0,x:0,m:0};if(r.a){p.h++;if(r.a.checkOut)p.m+=Math.round((new Date(r.a.checkOut)-new Date(r.a.checkIn))/60000)}if(r.cls==='low')p.l++;if(r.cls==='out')p.x++});
  const period=arp.from||arp.to?`${arp.from?fmtD(arp.from):'awal'} – ${arp.to?fmtD(arp.to):'sekarang'}`:'Semua periode';
  $('content').innerHTML=`<div class="toolbar"><h3>Laporan Absensi Pegawai</h3></div>
  <section class="panel form-panel"><form id="arpForm" class="filter-bar"><label class="field">Dari tanggal<input type="date" name="from" value="${arp.from}"></label><label class="field">Sampai tanggal<input type="date" name="to" value="${arp.to}"></label><label class="field">Pegawai<select name="emp"><option value="">Semua pegawai</option>${data.employees.map(e=>`<option value="${esc(e.id)}" ${e.id===arp.emp?'selected':''}>${esc(e.name)} (${esc(e.id)})</option>`).join('')}</select></label><button class="primary">Terapkan Filter</button></form></section>
  <div class="stats">${stat('Kehadiran',hadir,'✓',period)}${stat('Terlambat',telat,'◷','Toleransi 5 menit')}${stat('Tidak Hadir',absen,'✕','Shift terjadwal tanpa absen')}${stat('Total Jam Kerja',hm(work),'▤','Yang sudah check-out')}</div>
  <section class="panel"><div class="panel-title"><h3>Rekap per Pegawai</h3><span>${period}</span></div>${table(['Pegawai','Hadir','Terlambat','Tidak Hadir','Total Jam Kerja'],Object.keys(per).sort().map(n=>`<tr><td><b>${esc(n)}</b></td><td>${per[n].h}</td><td>${per[n].l}</td><td>${per[n].x}</td><td>${hm(per[n].m)}</td></tr>`),'Tidak ada data pada periode ini')}</section>
  <section class="panel" style="margin-top:18px"><div class="panel-title"><h3>Detail Absensi & Shift</h3><span>${rows.length} baris</span></div>${table(['Tanggal','Pegawai','Shift Terjadwal','Check-in','Check-out','Durasi','Status'],rows.map(r=>`<tr><td>${fmtD(r.date)}</td><td><b>${esc(r.name)}</b></td><td>${r.sc?r.sc.start+' – '+r.sc.end:'-'}</td><td>${r.a?tkey(r.a.checkIn):'-'}</td><td>${r.a&&r.a.checkOut?tkey(r.a.checkOut):'-'}</td><td>${r.a&&r.a.checkOut?hm(Math.round((new Date(r.a.checkOut)-new Date(r.a.checkIn))/60000)):'-'}</td><td><span class="status ${r.cls}">${r.st}</span></td></tr>`),'Tidak ada data pada periode ini')}</section>`;
  $('arpForm').onsubmit=e=>{e.preventDefault();const f=new FormData(e.target),a=f.get('from'),b=f.get('to');if(a&&b&&a>b){showToast('Tanggal awal melebihi tanggal akhir');return}arp={from:a,to:b,emp:f.get('emp')};render()};
}
