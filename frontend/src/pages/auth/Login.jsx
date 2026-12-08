import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { 
  MdVisibility, 
  MdVisibilityOff, 
  MdErrorOutline,
  MdShield,
  MdPeople,
  MdInsertChart,
  MdAccountBalance,
  MdVerifiedUser,
  MdLanguage,
  MdKeyboardArrowDown,
  MdLockOutline,
  MdPersonOutline,
  MdLock,
  MdUpdate,
  MdAdminPanelSettings,
  MdOutlineShield
} from 'react-icons/md';
import './Login.css';

const Login = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    
    if (!username.trim() || !password) {
      setError('Please enter both username and password.');
      return;
    }

    setIsSubmitting(true);
    
    const result = await login(username, password);
    
    if (result.success) {
      navigate('/dashboard');
    } else {
      setError(result.message);
      setIsSubmitting(false);
    }
  };

  const togglePasswordVisibility = () => {
    setShowPassword(!showPassword);
  };

  return (
    <div className="login-layout">
      <div className="login-main">
        {/* Left Branding Panel */}
        <div className="login-left-panel">
          <div className="left-panel-content">
            <div className="brand-logo-container">
              <div className="brand-icon">
                <MdPeople size={32} color="#00d68f" />
              </div>
              <div className="brand-text-container">
                <h1 className="brand-name">MicroLend</h1>
                <p className="brand-subtitle">Microfinance Rural Lending<br />Management System</p>
              </div>
            </div>

            <div className="branding-message">
              <h2>Empowering Communities.<br/>Enabling <span className="accent-text">Prosperity.</span></h2>
              <p className="branding-description">
                MicroLend is a comprehensive platform to manage rural lending operations, empower communities, and drive financial inclusion.
              </p>
            </div>

            <div className="features-row">
              <div className="feature-item">
                <MdOutlineShield size={24} className="feature-icon" />
                <h4>Secure & Trusted</h4>
                <p>Enterprise-grade security</p>
              </div>
              <div className="feature-item">
                <MdPeople size={24} className="feature-icon" />
                <h4>Community First</h4>
                <p>Empowering rural communities</p>
              </div>
              <div className="feature-item">
                <MdInsertChart size={24} className="feature-icon" />
                <h4>Data Driven</h4>
                <p>Better insights for better decisions</p>
              </div>
              <div className="feature-item">
                <MdAccountBalance size={24} className="feature-icon" />
                <h4>Compliant</h4>
                <p>Regulatory compliance ready</p>
              </div>
            </div>

            <div className="visual-container">
              <img src="/login_rural_visual.jpg" alt="Rural Community" className="rural-visual-img" />
              <div className="security-badge">
                <MdOutlineShield size={28} className="badge-icon" />
                <p>Your data is protected with<br/>advanced encryption and security<br/>best practices.</p>
              </div>
            </div>
          </div>
        </div>

        {/* Right Login Panel */}
        <div className="login-right-panel">
          <div className="language-selector">
            <MdLanguage size={20} />
            <span>English</span>
            <MdKeyboardArrowDown size={20} />
          </div>

          <div className="login-card-container">
            <div className="login-card">
              <div className="login-card-header">
                <div className="card-logo">
                  <MdPeople size={36} color="#00d68f" />
                </div>
                <h2>Welcome Back!</h2>
                <p>Sign in to access your lending operations dashboard</p>
              </div>

              {error && (
                <div className="error-message">
                  <MdErrorOutline size={18} />
                  <span>{error}</span>
                </div>
              )}

              <form onSubmit={handleSubmit} className="login-form">
                <div className="form-group">
                  <label htmlFor="username">Username or Email</label>
                  <div className="input-with-icon">
                    <MdPersonOutline className="input-icon" size={20} />
                    <input
                      type="text"
                      id="username"
                      value={username}
                      onChange={(e) => setUsername(e.target.value)}
                      placeholder="Enter your username or email"
                      disabled={isSubmitting}
                      className={error ? 'error-input' : ''}
                      autoComplete="username"
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label htmlFor="password">Password</label>
                  <div className="input-with-icon password-input-wrapper">
                    <MdLockOutline className="input-icon" size={20} />
                    <input
                      type={showPassword ? 'text' : 'password'}
                      id="password"
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      placeholder="Enter your password"
                      disabled={isSubmitting}
                      className={error ? 'error-input' : ''}
                      autoComplete="current-password"
                    />
                    <button 
                      type="button" 
                      className="password-toggle-btn"
                      onClick={togglePasswordVisibility}
                      aria-label={showPassword ? "Hide password" : "Show password"}
                      disabled={isSubmitting}
                    >
                      {showPassword ? <MdVisibilityOff size={20} /> : <MdVisibility size={20} />}
                    </button>
                  </div>
                </div>

                <div className="form-actions">
                  <label className="remember-me">
                    <input type="checkbox" disabled={isSubmitting} />
                    <span>Remember me</span>
                  </label>
                  <a href="#" className="forgot-password">Forgot Password?</a>
                </div>

                <button 
                  type="submit" 
                  className={`btn-submit ${isSubmitting ? 'loading' : ''}`}
                  disabled={isSubmitting}
                >
                  {isSubmitting ? (
                    <>
                      <span className="spinner"></span>
                      Signing in...
                    </>
                  ) : (
                    <>
                      <MdLockOutline size={20} />
                      Sign In
                    </>
                  )}
                </button>
              </form>
              
              <div className="secure-access-note">
                <MdVerifiedUser size={18} className="secure-icon" />
                <span>Secure Access • Authorized personnel only</span>
              </div>
            </div>
            
            <div className="login-footer">
              <p>© 2026 MicroLend. All rights reserved.</p>
            </div>
          </div>
        </div>
      </div>

      {/* Bottom Trust Strip */}
      <div className="trust-strip">
        <div className="trust-item">
          <div className="trust-icon-container">
            <MdLock size={24} className="trust-icon" />
          </div>
          <div className="trust-text">
            <h4>256-bit SSL Encryption</h4>
            <p>All data is securely encrypted and protected</p>
          </div>
        </div>
        <div className="trust-item">
          <div className="trust-icon-container success-icon">
            <MdVerifiedUser size={24} className="trust-icon" />
          </div>
          <div className="trust-text">
            <h4>Multi-layer Security</h4>
            <p>Enterprise grade protection at every layer</p>
          </div>
        </div>
        <div className="trust-item">
          <div className="trust-icon-container">
            <MdUpdate size={24} className="trust-icon" />
          </div>
          <div className="trust-text">
            <h4>99.9% System Uptime</h4>
            <p>Reliable and always available</p>
          </div>
        </div>
        <div className="trust-item">
          <div className="trust-icon-container purple-icon">
            <MdAdminPanelSettings size={24} className="trust-icon" />
          </div>
          <div className="trust-text">
            <h4>Role-based Access</h4>
            <p>Granular permissions and access control</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Login;
