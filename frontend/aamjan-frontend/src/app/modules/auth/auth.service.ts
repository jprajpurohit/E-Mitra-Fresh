import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { BehaviorSubject, Observable, throwError } from 'rxjs';
import { map } from 'rxjs/operators';
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}/auth`;
  private currentUserSubject: BehaviorSubject<any>;
  public currentUser: Observable<any>;
  constructor(private http: HttpClient, private router: Router) {
    const storedUser = localStorage.getItem('currentUser');
    this.currentUserSubject = new BehaviorSubject<any>(
      storedUser ? JSON.parse(storedUser) : null
    );
    this.currentUser = this.currentUserSubject.asObservable();
  }
  public get currentUserValue(): any {
    return this.currentUserSubject.value;
  }
  login(credentials: any): Observable<any> {
    if (!credentials.role) {
      return throwError(() => new Error('Please select your role.'));
    }
    return this.http.post<any>(`${this.apiUrl}/login`, credentials)
      .pipe(map(response => {
        const selectedRole = String(credentials.role).toUpperCase();
        const actualRole = String(response.role || '').toUpperCase();
        if (selectedRole !== actualRole) {
          throw new Error('Selected role does not match this account.');
        }
        const user = {
          id: response.id,
          token: response.token,
          role: actualRole,
          name: response.name
        };
        localStorage.setItem('currentUser', JSON.stringify(user));
        this.currentUserSubject.next(user);
        return user;
      }));
  }
  signup(registerData: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/register`, registerData);
  }
  logout(): void {
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
    this.router.navigate(['/auth/login']);
  }
  isLoggedIn(): boolean {
    return !!this.currentUserValue;
  }
  getToken(): string | null {
    return this.currentUserValue?.token || null;
  }
  getRole(): string | null {
    return this.currentUserValue?.role || null;
  }
  getName(): string | null {
    return this.currentUserValue?.name || null;
  }
}

