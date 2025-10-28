// API Base URL
const API_BASE_URL = 'http://localhost:8080/api';

// Show message to user
function showMessage(message, type = 'info') {
    const messageDiv = document.getElementById('message');
    if (messageDiv) {
        messageDiv.textContent = message;
        messageDiv.className = `message ${type}`;
        messageDiv.style.display = 'block';
        
        // Auto hide after 5 seconds
        setTimeout(() => {
            messageDiv.style.display = 'none';
        }, 5000);
    }
}

// Store token
function storeToken(accessToken, refreshToken, rememberMe = false) {
    const storage = rememberMe ? localStorage : sessionStorage;
    storage.setItem('access_token', accessToken);
    storage.setItem('refresh_token', refreshToken);
}

// Get access token
function getAccessToken() {
    return localStorage.getItem('access_token') || sessionStorage.getItem('access_token');
}

// Get refresh token
function getRefreshToken() {
    return localStorage.getItem('refresh_token') || sessionStorage.getItem('refresh_token');
}

// Remove tokens
function removeToken() {
    localStorage.removeItem('access_token');
    localStorage.removeItem('refresh_token');
    sessionStorage.removeItem('access_token');
    sessionStorage.removeItem('refresh_token');
}

// Login function
async function login(username, password, rememberMe = false) {
    const submitButton = document.querySelector('button[type="submit"]');
    const originalText = submitButton.textContent;
    
    try {
        submitButton.disabled = true;
        submitButton.textContent = 'Logging in...';
        
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, password })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showMessage('Login successful! Redirecting...', 'success');
            storeToken(data.accessToken, data.refreshToken, rememberMe);
            
            // Redirect to dashboard after 1 second
            setTimeout(() => {
                window.location.href = 'dashboard.html';
            }, 1000);
        } else {
            // Check if account is not activated
            if (data.message && data.message.includes('not activated')) {
                showMessage(data.message, 'error');
                // Redirect to verify page after 2 seconds
                setTimeout(() => {
                    window.location.href = `verify.html?username=${encodeURIComponent(username)}`;
                }, 2000);
            } else {
                showMessage(data.message || 'Login failed. Please check your username and password.', 'error');
            }
        }
    } catch (error) {
        console.error('Login error:', error);
        showMessage('An error occurred. Please try again later.', 'error');
    } finally {
        submitButton.disabled = false;
        submitButton.textContent = originalText;
    }
}

// Register function
async function register(username, email, password) {
    const submitButton = document.querySelector('button[type="submit"]');
    const originalText = submitButton.textContent;
    
    try {
        submitButton.disabled = true;
        submitButton.textContent = 'Signing up...';
        
        const response = await fetch(`${API_BASE_URL}/auth/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, email, password })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showMessage('Registration successful! Redirecting to verification page...', 'success');
            
            // Store username for verification page
            localStorage.setItem('pendingUsername', username);
            
            // Clear form
            document.getElementById('registerForm').reset();
            
            // Redirect to verify page after 2 seconds
            setTimeout(() => {
                window.location.href = `verify.html?username=${encodeURIComponent(username)}`;
            }, 2000);
        } else {
            showMessage(data.message || 'Registration failed. Please try again.', 'error');
        }
    } catch (error) {
        console.error('Register error:', error);
        showMessage('An error occurred. Please try again later.', 'error');
    } finally {
        submitButton.disabled = false;
        submitButton.textContent = originalText;
    }
}

// Verify account function
async function verifyAccount(username, verifyCode) {
    const submitButton = document.querySelector('button[type="submit"]');
    const originalText = submitButton.textContent;
    
    try {
        submitButton.disabled = true;
        submitButton.textContent = 'Verifying...';
        
        const response = await fetch(`${API_BASE_URL}/auth/verify`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, verifyCode })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showMessage('Account verified successfully! Redirecting to login...', 'success');
            
            // Clear pending username
            localStorage.removeItem('pendingUsername');
            
            // Redirect to login after 2 seconds
            setTimeout(() => {
                window.location.href = 'index.html';
            }, 2000);
        } else {
            showMessage(data.message || 'Verification failed. Please check your code and try again.', 'error');
        }
    } catch (error) {
        console.error('Verify error:', error);
        showMessage('An error occurred. Please try again later.', 'error');
    } finally {
        submitButton.disabled = false;
        submitButton.textContent = originalText;
    }
}

// Get user profile
async function getUserProfile() {
    let token = getAccessToken();
    
    if (!token) {
        window.location.href = 'index.html';
        return null;
    }
    
    try {
        let response = await fetch(`${API_BASE_URL}/users/profile`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json',
            }
        });

        // If token expired, try to refresh
        if (response.status === 401 || response.status === 403) {
            const refreshed = await refreshAccessToken();
            if (refreshed) {
                // Retry with new token
                token = getAccessToken();
                response = await fetch(`${API_BASE_URL}/users/profile`, {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json',
                    }
                });
            } else {
                removeToken();
                showMessage('Session expired. Please login again.', 'error');
                setTimeout(() => {
                    window.location.href = 'index.html';
                }, 1500);
                return null;
            }
        }
        
        if (response.ok) {
            return await response.json();
        } else {
            throw new Error('Failed to fetch user profile');
        }
    } catch (error) {
        console.error('Get profile error:', error);
        showMessage('Unable to load user information.', 'error');
        return null;
    }
}

// Refresh access token using refresh token
async function refreshAccessToken() {
    const refreshToken = getRefreshToken();
    
    if (!refreshToken) {
        return false;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/auth/refresh`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ refreshToken })
        });
        
        if (response.ok) {
            const data = await response.json();
            // Update access token, keep same refresh token
            const storage = localStorage.getItem('refresh_token') ? localStorage : sessionStorage;
            storage.setItem('access_token', data.accessToken);
            console.log('Access token refreshed successfully');
            return true;
        } else {
            console.error('Failed to refresh token');
            return false;
        }
    } catch (error) {
        console.error('Refresh token error:', error);
        return false;
    }
}

// Logout function
function logout() {
    removeToken();
    showMessage('Logged out successfully!', 'success');
    setTimeout(() => {
        window.location.href = 'index.html';
    }, 500);
}

// Check if user is authenticated
function isAuthenticated() {
    return !!(getAccessToken() && getRefreshToken());
}

// Protect page (redirect to login if not authenticated)
async function protectPage() {
    if (!isAuthenticated()) {
        window.location.href = 'index.html';
        return false;
    }
    return true;
}
