import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createGroup } from '../../api/groupApi';
import { MdArrowBack, MdSave, MdWarning, MdCheckCircle } from 'react-icons/md';
import './Groups.css';

const GroupForm = () => {
  const navigate = useNavigate();
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  const [formData, setFormData] = useState({
    groupType: 'JLG',
    groupName: '',
    branchId: '11111111-1111-1111-1111-111111111111', // Dummy default
    meetingDay: 'MONDAY',
    meetingFrequency: 'WEEKLY'
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    setSuccess(null);

    try {
      await createGroup(formData);
      setSuccess('Group created successfully.');
      setTimeout(() => navigate('/groups'), 1500);
    } catch (err) {
      if (err.response?.data?.errors) {
        const errorMessages = Object.entries(err.response.data.errors)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join(', ');
        setError(errorMessages);
      } else {
        setError(err.response?.data?.message || 'Failed to create group.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="group-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/groups')} style={{background: 'none', border: 'none', color: 'var(--color-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', marginBottom: '1rem'}}>
            <MdArrowBack size={20} />
            <span>Back to List</span>
          </button>
          <h1>Create New Joint Liability Group</h1>
          <p>Enter details to register a new JLG.</p>
        </div>
      </div>

      {error && (
        <div className="error-banner" style={{ backgroundColor: '#fee2e2', color: '#991b1b', padding: '1rem', borderRadius: 'var(--radius-md)', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <MdWarning size={20} />
          <span>{error}</span>
        </div>
      )}

      {success && (
        <div className="success-banner" style={{ backgroundColor: '#dcfce7', color: '#166534', padding: '1rem', borderRadius: 'var(--radius-md)', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <MdCheckCircle size={20} />
          <span>{success}</span>
        </div>
      )}

      <form className="details-card" onSubmit={handleSubmit}>
        <div className="card-header">
          <h3>Group Details</h3>
        </div>
        
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem', marginBottom: '2rem' }}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <label style={{ fontSize: '0.9rem', fontWeight: '500', color: 'var(--color-secondary)' }}>Group Name *</label>
            <input
              type="text"
              name="groupName"
              value={formData.groupName}
              onChange={handleChange}
              required
              style={{ padding: '0.75rem', border: '1px solid #e2e8f0', borderRadius: 'var(--radius-md)' }}
            />
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <label style={{ fontSize: '0.9rem', fontWeight: '500', color: 'var(--color-secondary)' }}>Group Type *</label>
            <select
              name="groupType"
              value={formData.groupType}
              onChange={handleChange}
              style={{ padding: '0.75rem', border: '1px solid #e2e8f0', borderRadius: 'var(--radius-md)', backgroundColor: 'white' }}
            >
              <option value="JLG">Joint Liability Group (JLG)</option>
              <option value="SHG">Self Help Group (SHG)</option>
            </select>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <label style={{ fontSize: '0.9rem', fontWeight: '500', color: 'var(--color-secondary)' }}>Branch ID *</label>
            <input
              type="text"
              name="branchId"
              value={formData.branchId}
              onChange={handleChange}
              required
              style={{ padding: '0.75rem', border: '1px solid #e2e8f0', borderRadius: 'var(--radius-md)' }}
            />
          </div>
          
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <label style={{ fontSize: '0.9rem', fontWeight: '500', color: 'var(--color-secondary)' }}>Meeting Day *</label>
            <select
              name="meetingDay"
              value={formData.meetingDay}
              onChange={handleChange}
              style={{ padding: '0.75rem', border: '1px solid #e2e8f0', borderRadius: 'var(--radius-md)', backgroundColor: 'white' }}
            >
              <option value="MONDAY">Monday</option>
              <option value="TUESDAY">Tuesday</option>
              <option value="WEDNESDAY">Wednesday</option>
              <option value="THURSDAY">Thursday</option>
              <option value="FRIDAY">Friday</option>
              <option value="SATURDAY">Saturday</option>
              <option value="SUNDAY">Sunday</option>
            </select>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <label style={{ fontSize: '0.9rem', fontWeight: '500', color: 'var(--color-secondary)' }}>Meeting Frequency *</label>
            <select
              name="meetingFrequency"
              value={formData.meetingFrequency}
              onChange={handleChange}
              style={{ padding: '0.75rem', border: '1px solid #e2e8f0', borderRadius: 'var(--radius-md)', backgroundColor: 'white' }}
            >
              <option value="WEEKLY">Weekly</option>
              <option value="BIWEEKLY">Biweekly (Every 2 weeks)</option>
              <option value="MONTHLY">Monthly</option>
            </select>
          </div>
        </div>

        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '1rem', marginTop: '2rem', paddingTop: '1.5rem', borderTop: '1px solid #e2e8f0' }}>
          <button type="button" onClick={() => navigate('/groups')} disabled={submitting} style={{ padding: '0.75rem 1.5rem', border: '1px solid #e2e8f0', borderRadius: 'var(--radius-md)', backgroundColor: 'white', cursor: 'pointer' }}>
            Cancel
          </button>
          <button type="submit" disabled={submitting} style={{ padding: '0.75rem 1.5rem', border: 'none', borderRadius: 'var(--radius-md)', backgroundColor: 'var(--color-primary)', color: 'white', display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer' }}>
            <MdSave size={20} />
            <span>{submitting ? 'Creating...' : 'Create Group'}</span>
          </button>
        </div>
      </form>
    </div>
  );
};

export default GroupForm;
