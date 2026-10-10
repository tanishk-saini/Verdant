/**
 * Auth Module - Login, Register, Demo Quick Login
 */

const Auth = {
  initLogin() {
    const loginForm = document.getElementById('login-form');
    if (loginForm) {
      loginForm.addEventListener('submit', (e) => this.handleLogin(e));
    }
  },

  initRegister() {
    const regForm = document.getElementById('register-form');
    if (regForm) {
      regForm.addEventListener('submit', (e) => this.handleRegister(e));
    }
  },

  async handleLogin(e) {
    e.preventDefault();
    const btn = document.getElementById('login-submit-btn');
    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value;

    btn.disabled = true;
    btn.textContent = 'Authenticating...';

    try {
      const res = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      });
      const data = await res.json();

      if (data.success && data.data) {
        App.showToast('Login successful! Redirecting...', 'success');
        const role = data.data.role;
        setTimeout(() => {
          if (role === 'ROLE_ADMIN') {
            window.location.href = '/admin-dashboard.html';
          } else if (role === 'ROLE_ARTIST') {
            window.location.href = '/artist-dashboard.html';
          } else {
            window.location.href = '/gallery.html';
          }
        }, 500);
      } else {
        App.showToast(data.message || 'Invalid credentials. Please try again.', 'error');
        btn.disabled = false;
        btn.textContent = 'Sign In';
      }
    } catch (err) {
      App.showToast('Network error during authentication.', 'error');
      btn.disabled = false;
      btn.textContent = 'Sign In';
    }
  },

  async handleRegister(e) {
    e.preventDefault();
    const btn = document.getElementById('register-submit-btn');
    const fullName = document.getElementById('fullName').value.trim();
    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value;
    const role = document.getElementById('role').value;
    const bio = document.getElementById('bio') ? document.getElementById('bio').value.trim() : '';
    const location = document.getElementById('location') ? document.getElementById('location').value.trim() : '';
    const website = document.getElementById('website') ? document.getElementById('website').value.trim() : '';

    btn.disabled = true;
    btn.textContent = 'Creating account...';

    try {
      const res = await fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ fullName, email, password, role, bio, location, website })
      });
      const data = await res.json();

      if (data.success && data.data) {
        App.showToast('Account created successfully!', 'success');
        setTimeout(() => {
          if (role === 'ROLE_ARTIST') {
            window.location.href = '/artist-dashboard.html';
          } else {
            window.location.href = '/gallery.html';
          }
        }, 500);
      } else {
        App.showToast(data.message || 'Registration failed. Please check inputs.', 'error');
        btn.disabled = false;
        btn.textContent = 'Create Account';
      }
    } catch (err) {
      App.showToast('Network error during registration.', 'error');
      btn.disabled = false;
      btn.textContent = 'Create Account';
    }
  },

  fillDemo(email, password) {
    const emailInput = document.getElementById('email');
    const pwdInput = document.getElementById('password');
    if (emailInput && pwdInput) {
      emailInput.value = email;
      pwdInput.value = password;
    }
  }
};
