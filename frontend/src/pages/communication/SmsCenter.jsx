import React, { useState } from 'react';
import { communicationApi } from '../../api/communicationApi';
import './Communication.css';

function SmsCenter() {
    const [mobileNumber, setMobileNumber] = useState('');
    const [message, setMessage] = useState('');
    const [status, setStatus] = useState(null); // { type: 'success' | 'error', text: string }
    const [isSubmitting, setIsSubmitting] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();
        
        if (!mobileNumber || !message) {
            setStatus({ type: 'error', text: 'Please fill in all fields.' });
            return;
        }

        try {
            setIsSubmitting(true);
            setStatus(null);
            
            await communicationApi.sendSms({
                mobileNumber,
                message
            });
            
            setStatus({ type: 'success', text: 'SMS sent successfully! (Mocked in backend)' });
            setMobileNumber('');
            setMessage('');
        } catch (error) {
            console.error('Error sending SMS:', error);
            setStatus({ type: 'error', text: 'Failed to send SMS. Please try again.' });
        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <div className="communication-container">
            <div className="communication-header">
                <h1>SMS Center</h1>
            </div>
            
            <div className="communication-card">
                <h2>Compose Message</h2>
                
                {status && (
                    <div className={`alert ${status.type === 'success' ? 'alert-success' : 'alert-danger'}`} style={{ marginBottom: '20px' }}>
                        {status.text}
                    </div>
                )}
                
                <form className="sms-form" onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label htmlFor="mobileNumber">Recipient Mobile Number *</label>
                        <input
                            type="text"
                            id="mobileNumber"
                            value={mobileNumber}
                            onChange={(e) => setMobileNumber(e.target.value)}
                            placeholder="e.g. +91 9876543210"
                            required
                        />
                        <span className="sms-help-text">Enter the mobile number exactly as registered.</span>
                    </div>
                    
                    <div className="form-group">
                        <label htmlFor="message">Message Body *</label>
                        <textarea
                            id="message"
                            value={message}
                            onChange={(e) => setMessage(e.target.value)}
                            placeholder="Type your message here..."
                            required
                            maxLength={160}
                        />
                        <span className="sms-help-text">
                            {message.length} / 160 characters
                        </span>
                    </div>
                    
                    <div style={{ marginTop: '10px' }}>
                        <button 
                            type="submit" 
                            className="btn btn-primary"
                            disabled={isSubmitting}
                        >
                            {isSubmitting ? 'Sending...' : 'Send SMS'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}

// Simple fix for a typo in state hook initialisation above: 
// function SmsCenter() { const [mobileNumber, setMobileNumber] = useState(''); ... }
export default SmsCenter;
