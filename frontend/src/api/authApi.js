import httpClient from './httpClient';

export function login({ username, password }) {
  return httpClient
    .post('/v1/auth/login', { username, password })
    .then((res) => res.responseDetails);
}

export function registerClient(payload) {
  return httpClient
    .post('/v1/auth/register/client', payload)
    .then((res) => res.responseDetails);
}

export function registerEmployee(payload) {
  return httpClient
    .post('/v1/auth/register/employee', payload)
    .then((res) => res.responseDetails);
}
