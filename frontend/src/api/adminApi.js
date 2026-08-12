import httpClient from './httpClient';

export function getMyProfile() {
  return httpClient.get('/v1/admin/profile').then((res) => res.responseDetails);
}

export function listEmployees() {
  return httpClient.get('/v1/admin/employees').then((res) => res.responseDetails);
}

export function getPendingEmployees() {
  return httpClient.get('/v1/admin/employees?status=PENDING').then((res) => res.responseDetails);
}

export function decideEmployee(employeeId, payload) {
  return httpClient
    .put(`/v1/admin/employees/${employeeId}/registration`, payload)
    .then((res) => res.responseDetails);
}

export function getEmployeeProfile(employeeId) {
  return httpClient
    .get(`/v1/admin/employees/${employeeId}`)
    .then((res) => res.responseDetails);
}

export function getClientAccounts(clientId) {
  return httpClient
    .get(`/v1/employees/clients/${clientId}/accounts`)
    .then((res) => res.responseDetails);
}

export function getClientTransactions(clientId) {
  return httpClient
    .get(`/v1/clients/${clientId}/transactions`)
    .then((res) => res.responseDetails);
}

export function getClientProfile(clientId) {
  return httpClient
    .get(`/v1/admin/clients/${clientId}`)
    .then((res) => res.responseDetails);
}

export function listClients() {
  return httpClient.get('/v1/admin/clients').then((res) => res.responseDetails);
}

export function deactivateEmployeeDirectly(employeeId, payload) {
  return httpClient
    .put(`/v1/admin/employees/${employeeId}/deactivation`, payload)
    .then((res) => res.responseDetails);
}

export function deactivateClientDirectly(clientId, payload) {
  return httpClient
    .put(`/v1/admin/clients/${clientId}/deactivation`, payload)
    .then((res) => res.responseDetails);
}

export function deactivateAccountDirectly(accountId, payload) {
  return httpClient
    .put(`/v1/admin/accounts/${accountId}`, payload)
    .then((res) => res.responseDetails);
}

export function getDashboardStats() {
  return httpClient.get('/v1/admin/statistics').then((res) => res.responseDetails);
}

export function getPendingEmployeeDeactivations() {
  return httpClient.get('/v1/admin/deactivation-requests?status=PENDING').then((res) => res.responseDetails);
}

export function approveEmployeeDeactivation(employeeId, payload) {
  return httpClient
    .put(`/v1/admin/deactivation-requests/employees/${employeeId}`, payload)
    .then((res) => res.responseDetails);
}
