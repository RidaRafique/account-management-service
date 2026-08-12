import httpClient from './httpClient';

export function getBranches() {
  return httpClient
    .get('/v1/branches')
    .then((res) => res.responseDetails);
}

export function getTransferRecipients(clientId) {
  return httpClient
    .get(`/v1/clients/${clientId}/transfer-recipients`)
    .then((res) => res.responseDetails);
}

export function getMyProfile() {
  return httpClient.get('/v1/clients/profile').then((res) => res.responseDetails);
}

export function getClientProfile(clientId) {
  return httpClient
    .get(`/v1/clients/${clientId}`)
    .then((res) => res.responseDetails);
}

export function createTransaction(payload) {
  return httpClient
    .post('/v1/clients/transactions', payload)
    .then((res) => res.responseDetails);
}

export function getClientTransactionHistory(clientId) {
  return httpClient
    .get(`/v1/clients/${clientId}/transactions`)
    .then((res) => res.responseDetails);
}

export function getClientAccounts(clientId) {
  return httpClient
    .get(`/v1/clients/${clientId}/accounts`)
    .then((res) => res.responseDetails);
}

export function requestAccount(payload) {
  return httpClient.post('/v1/clients/accounts', payload).then((res) => res.responseDetails);
}

export function requestClientDeactivation() {
  return httpClient.post('/v1/clients/deactivation-requests').then((res) => res.responseDetails);
}

export function requestAccountDeactivation(accountId) {
  return httpClient
    .post(`/v1/clients/accounts/${accountId}/deactivation-requests`)
    .then((res) => res.responseDetails);
}
