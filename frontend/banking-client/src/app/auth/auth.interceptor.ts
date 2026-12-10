import { HttpInterceptorFn } from '@angular/common/http';

// Adds "Authorization: Bearer <token>" to every request after login.
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const token = localStorage.getItem('banking_token');

  if (!token) {
    return next(request);
  }

  const requestWithToken = request.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`,
    },
  });

  return next(requestWithToken);
};
