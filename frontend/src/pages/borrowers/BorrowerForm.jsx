import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { getBorrowerById, createBorrower, updateBorrower, checkDuplicate } from '../../api/borrowerApi';
import { MdArrowBack, MdSave, MdWarning, MdCheckCircle } from 'react-icons/md';
import './BorrowerForm.css';

const BorrowerForm = () => {
  const navigate = useNavigate();
  const { id } = useParams();
  const isEditMode = !!id;

  const [loading, setLoading] = useState(isEditMode);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  const [formData, setFormData] = useState({
    aadhaarNumber: '',
    panNumber: '',
    fullName: '',
    mobile: '',
    dateOfBirth: '',
    gender: 'MALE',
    addressVillage: '',
    addressDistrict: '',
    addressState: '',
    pincode: '',
    incomeMonthly: '',
    occupationType: '',
    householdMembers: 0,
    householdAnnualExpenses: 0
  });

  useEffect(() => {
    if (isEditMode) {
      const fetchBorrower = async () => {
        try {
          const data = await getBorrowerById(id);
          setFormData({
            ...data,
            // Format dates for input type date
            dateOfBirth: data.dateOfBirth ? data.dateOfBirth.substring(0, 10) : '',
            // Mask sensitive data in edit mode
            aadhaarNumber: data.aadhaarNumber ? '********' + data.aadhaarNumber.slice(-4) : '',
            panNumber: data.panNumber ? '******' + data.panNumber.slice(-4) : ''
          });
        } catch (err) {
          setError('Failed to load borrower data.');
        } finally {
          setLoading(false);
        }
      };
      fetchBorrower();
    }
  }, [id, isEditMode]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleDuplicateCheck = async () => {
    if (isEditMode) return true; // Only check on creation typically, or rely on backend for edit
    try {
      if (formData.aadhaarNumber && formData.mobile && formData.panNumber) {
        await checkDuplicate({
          aadhaar: formData.aadhaarNumber,
          mobile: formData.mobile,
          pan: formData.panNumber
        });
      }
      return true;
    } catch (err) {
      setError(err.response?.data?.message || 'Duplicate check failed.');
      return false;
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    setSuccess(null);

    const isUnique = await handleDuplicateCheck();
    if (!isUnique && !isEditMode) {
      setSubmitting(false);
      return;
    }

    try {
      if (isEditMode) {
        // Prepare update DTO
        const updateData = {
          mobile: formData.mobile,
          addressVillage: formData.addressVillage,
          addressDistrict: formData.addressDistrict,
          addressState: formData.addressState,
          pincode: formData.pincode,
          incomeMonthly: formData.incomeMonthly,
          occupationType: formData.occupationType,
          householdMembers: formData.householdMembers,
          householdAnnualExpenses: formData.householdAnnualExpenses
        };
        await updateBorrower(id, updateData);
        setSuccess('Borrower updated successfully.');
        setTimeout(() => navigate('/borrowers'), 1500);
      } else {
        await createBorrower(formData);
        setSuccess('Borrower registered successfully.');
        setTimeout(() => navigate('/borrowers'), 1500);
      }
    } catch (err) {
      // Handle validation errors from backend
      if (err.response?.data?.errors) {
        const errorMessages = Object.entries(err.response.data.errors)
                                    .map(([field, msg]) => `${field}: ${msg}`)
                                    .join(', ');
        setError(errorMessages);
      } else {
        setError(err.response?.data?.message || 'Failed to save borrower.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="form-container">
        <div className="table-loading">
          <div className="spinner"></div>
          <p>Loading borrower data...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="form-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/borrowers')}>
            <MdArrowBack size={20} />
            <span>Back to List</span>
          </button>
          <h1>{isEditMode ? 'Edit Borrower' : 'Register New Borrower'}</h1>
          <p>{isEditMode ? 'Update existing borrower information.' : 'Enter details to register a new borrower.'}</p>
        </div>
      </div>

      {error && (
        <div className="error-banner">
          <MdWarning size={20} />
          <span>{error}</span>
        </div>
      )}

      {success && (
        <div className="success-banner">
          <MdCheckCircle size={20} />
          <span>{success}</span>
        </div>
      )}

      <form className="form-card" onSubmit={handleSubmit}>
        
        <div className="form-section">
          <h3>Personal Details</h3>
          <div className="form-grid">
            <div className="form-group">
              <label>Full Name *</label>
              <input 
                type="text" 
                name="fullName" 
                value={formData.fullName} 
                onChange={handleChange} 
                required 
                disabled={isEditMode}
              />
            </div>
            <div className="form-group">
              <label>Date of Birth *</label>
              <input 
                type="date" 
                name="dateOfBirth" 
                value={formData.dateOfBirth} 
                onChange={handleChange} 
                required 
                disabled={isEditMode}
              />
            </div>
            <div className="form-group">
              <label>Gender *</label>
              <select name="gender" value={formData.gender} onChange={handleChange} disabled={isEditMode}>
                <option value="MALE">Male</option>
                <option value="FEMALE">Female</option>
                <option value="OTHER">Other</option>
              </select>
            </div>
            <div className="form-group">
              <label>Mobile Number *</label>
              <input 
                type="text" 
                name="mobile" 
                value={formData.mobile} 
                onChange={handleChange} 
                required 
                pattern="^[6-9]\d{9}$"
                title="Must be a valid 10-digit mobile number"
              />
            </div>
          </div>
        </div>

        <div className="form-section">
          <h3>KYC Details</h3>
          <div className="form-grid">
            <div className="form-group">
              <label>Aadhaar Number *</label>
              <input 
                type="text" 
                name="aadhaarNumber" 
                value={formData.aadhaarNumber} 
                onChange={handleChange} 
                required={!isEditMode}
                disabled={isEditMode}
                pattern="^\d{12}$"
                placeholder={isEditMode ? '********' : '12-digit Aadhaar'}
              />
            </div>
            <div className="form-group">
              <label>PAN Number *</label>
              <input 
                type="text" 
                name="panNumber" 
                value={formData.panNumber} 
                onChange={handleChange} 
                required={!isEditMode}
                disabled={isEditMode}
                pattern="^[A-Z]{5}[0-9]{4}[A-Z]{1}$"
                placeholder={isEditMode ? '********' : 'ABCDE1234F'}
              />
            </div>
          </div>
        </div>

        <div className="form-section">
          <h3>Address Details</h3>
          <div className="form-grid">
            <div className="form-group">
              <label>Village/Locality *</label>
              <input 
                type="text" 
                name="addressVillage" 
                value={formData.addressVillage} 
                onChange={handleChange} 
                required 
              />
            </div>
            <div className="form-group">
              <label>District *</label>
              <input 
                type="text" 
                name="addressDistrict" 
                value={formData.addressDistrict} 
                onChange={handleChange} 
                required 
              />
            </div>
            <div className="form-group">
              <label>State *</label>
              <input 
                type="text" 
                name="addressState" 
                value={formData.addressState} 
                onChange={handleChange} 
                required 
              />
            </div>
            <div className="form-group">
              <label>Pincode *</label>
              <input 
                type="text" 
                name="pincode" 
                value={formData.pincode} 
                onChange={handleChange} 
                required 
                pattern="^[1-9][0-9]{5}$"
              />
            </div>
          </div>
        </div>

        <div className="form-section">
          <h3>Financial Details</h3>
          <div className="form-grid">
            <div className="form-group">
              <label>Occupation Type *</label>
              <input 
                type="text" 
                name="occupationType" 
                value={formData.occupationType} 
                onChange={handleChange} 
                required 
              />
            </div>
            <div className="form-group">
              <label>Monthly Income (₹) *</label>
              <input 
                type="number" 
                name="incomeMonthly" 
                value={formData.incomeMonthly} 
                onChange={handleChange} 
                required 
                min="1500"
              />
            </div>
            <div className="form-group">
              <label>Household Members</label>
              <input 
                type="number" 
                name="householdMembers" 
                value={formData.householdMembers} 
                onChange={handleChange} 
                min="0"
              />
            </div>
            <div className="form-group">
              <label>Household Annual Expenses (₹)</label>
              <input 
                type="number" 
                name="householdAnnualExpenses" 
                value={formData.householdAnnualExpenses} 
                onChange={handleChange} 
                min="0"
              />
            </div>
          </div>
        </div>

        <div className="form-actions">
          <button type="button" className="btn-secondary" onClick={() => navigate('/borrowers')} disabled={submitting}>
            Cancel
          </button>
          <button type="submit" className="btn-primary" disabled={submitting}>
            <MdSave size={20} />
            <span>{submitting ? 'Saving...' : 'Save Borrower'}</span>
          </button>
        </div>
      </form>
    </div>
  );
};

export default BorrowerForm;
