const API = '/api/v1/patients';
const $ = (id) => document.getElementById(id);
let currentRows = [];

function showAlert(message, type = 'danger') {
  $('alertArea').innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">${escapeHtml(message)}<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button></div>`;
}
function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
}
async function request(url, options = {}) {
  const response = await fetch(url, { headers: {'Content-Type':'application/json', ...(options.headers || {})}, ...options });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try { const data = await response.json(); message = data.error || data.message || message; } catch {}
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}
function renderRows(rows) {
  currentRows = rows;
  $('recordCount').textContent = `${rows.length} record${rows.length === 1 ? '' : 's'}`;
  $('patientTable').innerHTML = rows.length ? rows.map(p => `<tr>
    <td>${p.patientId}</td><td>${escapeHtml(p.patientName)}</td><td>${p.age}</td><td>${escapeHtml(p.gender)}</td>
    <td>${escapeHtml(p.admissionDate)}</td><td>${escapeHtml(p.ailment)}</td><td>${escapeHtml(p.assignedDoctor)}</td>
    <td class="text-nowrap"><button class="btn btn-sm btn-outline-primary" data-edit="${p.patientId}">Edit</button><button class="btn btn-sm btn-outline-danger" data-delete="${p.patientId}">Delete</button></td>
  </tr>`).join('') : '<tr><td colspan="8" class="text-center text-muted">No patient records found.</td></tr>';
}
async function loadAll() { try { renderRows(await request(API)); $('reportSummary').textContent = ''; } catch(e) { showAlert(e.message); } }
function formPayload() {
  const payload = { patientName:$('patientName').value.trim(), age:Number($('age').value), gender:$('gender').value,
    admissionDate:$('admissionDate').value, ailment:$('ailment').value.trim(), assignedDoctor:$('assignedDoctor').value.trim() };
  if (!payload.patientName || !payload.gender || !payload.admissionDate || !payload.ailment || !payload.assignedDoctor || $('age').value === '') throw new Error('Please complete all fields.');
  if (!Number.isInteger(payload.age) || payload.age < 0 || payload.age > 120) throw new Error('Age must be between 0 and 120.');
  return payload;
}
$('patientForm').addEventListener('submit', async e => {
  e.preventDefault();
  try {
    const id = $('patientId').value;
    await request(id ? `${API}/${id}` : API, { method:id ? 'PUT' : 'POST', body:JSON.stringify(formPayload()) });
    showAlert(id ? 'Patient updated successfully.' : 'Patient added successfully.', 'success');
    $('patientForm').reset(); $('patientId').value = ''; $('saveBtn').textContent = 'Save patient'; await loadAll();
  } catch(err) { showAlert(err.message); }
});
$('patientTable').addEventListener('click', async e => {
  const editId = e.target.dataset.edit, deleteId = e.target.dataset.delete;
  if (editId) {
    try {
      const p = await request(`${API}/${editId}`); $('patientId').value = p.patientId;
      ['patientName','age','gender','admissionDate','ailment','assignedDoctor'].forEach(k => $(k).value = p[k]);
      $('saveBtn').textContent = 'Update patient'; window.scrollTo({top:0,behavior:'smooth'});
    } catch(err) { showAlert(err.message); }
  }
  if (deleteId && confirm('Are you sure you want to delete this patient?')) {
    try { await request(`${API}/${deleteId}`, {method:'DELETE'}); showAlert('Patient deleted.', 'success'); await loadAll(); }
    catch(err) { showAlert(err.message); }
  }
});
$('newPatientBtn').addEventListener('click', () => { $('patientForm').reset(); $('patientId').value=''; $('saveBtn').textContent='Save patient'; window.scrollTo({top:0,behavior:'smooth'}); });
$('cancelBtn').addEventListener('click', () => { $('patientId').value=''; $('saveBtn').textContent='Save patient'; });
$('allBtn').addEventListener('click', loadAll);
$('dateReportBtn').addEventListener('click', async () => {
  try {
    const start=$('startDate').value, end=$('endDate').value;
    if (!start || !end) throw new Error('Select both admission dates.');
    const params = new URLSearchParams({start,end}); renderRows(await request(`${API}/reports/admissions?${params}`));
    $('reportSummary').textContent = `Admissions from ${start} to ${end}`;
  } catch(e) { showAlert(e.message); }
});
$('ailmentReportBtn').addEventListener('click', async () => {
  try { const ailment=$('ailmentFilter').value.trim(); if (!ailment) throw new Error('Enter an ailment keyword.');
    renderRows(await request(`${API}/reports/ailment?${new URLSearchParams({ailment})}`)); $('reportSummary').textContent=`Ailment search: ${ailment}`;
  } catch(e) { showAlert(e.message); }
});
$('doctorReportBtn').addEventListener('click', async () => {
  try { const doctor=$('doctorFilter').value.trim(); if (!doctor) throw new Error('Enter a doctor name.');
    renderRows(await request(`${API}/reports/doctor?${new URLSearchParams({doctor})}`)); $('reportSummary').textContent=`Doctor report: ${doctor}`;
  } catch(e) { showAlert(e.message); }
});
$('doctorCountsBtn').addEventListener('click', async () => {
  try { const data=await request(`${API}/reports/doctor-counts`);
    const entries=Object.entries(data); $('reportSummary').innerHTML = entries.length
      ? `<strong>Patient count by doctor:</strong><ul class="mb-0">${entries.map(([name,count])=>`<li>${escapeHtml(name)}: ${count}</li>`).join('')}</ul>`
      : 'No doctor report data available.';
  } catch(e) { showAlert(e.message); }
});
loadAll();
