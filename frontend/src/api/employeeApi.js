import httpClient from './httpClient';

export function getMyProfile() {
  return httpClient.get('/v1/employees/profile').then((res) => res.responseDetails);
}

export function getAllClients() {
  return httpClient.get('/v1/employees/clients').then((res) => res.responseDetails);
}

export function getPendingClients() {
  return httpClient.get('/v1/employees/clients?status=PENDING').then((res) => res.responseDetails);
}

export function decideClientRegistration(clientId, payload) {
  return httpClient
    .put(`/v1/employees/clients/${clientId}/registration`, payload)
    .then((res) => res.responseDetails);
}

export function getClientAccounts(clientId) {
  return httpClient
    .get(`/v1/employees/clients/${clientId}/accounts`)
    .then((res) => res.responseDetails);
}

export function getPendingAccounts() {
  return httpClient.get('/v1/employees/accounts?status=PENDING').then((res) => res.responseDetails);
}

export function decideAccount(accountId, payload) {
  return httpClient
    .put(`/v1/employees/accounts/${accountId}/registration`, payload)
    .then((res) => res.responseDetails);
}

export function decideTransaction(transactionId, payload) {
  return httpClient
    .put(`/v1/employees/transactions/${transactionId}`, payload)
    .then((res) => res.responseDetails);
}

export function getPendingTransactions() {
  return httpClient.get('/v1/employees/transactions?status=PENDING').then((res) => res.responseDetails);
}

export function getEmployeeDashboardStats() {
  return httpClient.get('/v1/employees/statistics').then((res) => res.responseDetails);
}

export function requestEmployeeDeactivation() {
  return httpClient.post('/v1/employees/deactivation-requests').then((res) => res.responseDetails);
}

export function getPendingClientDeactivations() {
  return httpClient.get('/v1/employees/deactivation-requests?status=PENDING&type=CLIENT').then((res) => res.responseDetails);
}

export function approveClientDeactivation(clientId, payload) {
  return httpClient
    .put(`/v1/employees/clients/${clientId}/deactivation`, payload)
    .then((res) => res.responseDetails);
}

export function getPendingAccountDeactivations() {
  return httpClient.get('/v1/employees/deactivation-requests?status=PENDING&type=ACCOUNT').then((res) => res.responseDetails);
}

export function approveAccountDeactivation(accountId, payload) {
  return httpClient
    .put(`/v1/employees/accounts/${accountId}/deactivation`, payload)
    .then((res) => res.responseDetails);
}

export function getClientTransactions(clientId) {
  return httpClient
    .get(`/v1/clients/${clientId}/transactions`)
    .then((res) => res.responseDetails);
}

export function getClientProfile(clientId) {
  return httpClient
    .get(`/v1/employees/clients/${clientId}`)
    .then((res) => res.responseDetails);
}
