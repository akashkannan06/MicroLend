import React, { useState } from 'react';
import { saveCustomReport, generateCustomReport, exportCustomReport } from '../../api/reportingApi';
import { MdAdd, MdDownload, MdPlayArrow, MdPictureAsPdf, MdTableChart, MdViewList } from 'react-icons/md';

const AVAILABLE_FIELDS = [
  'loanNumber',
  'borrowerName',
  'disbursedAmount',
  'outstandingAmount',
  'status',
  'productName',
  'interestRate'
];

const CustomReportsView = () => {
  const [reportData, setReportData] = useState({
    name: '',
    description: '',
    selectedFields: [],
    filters: {}
  });

  const [activeReportId, setActiveReportId] = useState(null);
  const [generatedData, setGeneratedData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleFieldToggle = (field) => {
    setReportData(prev => ({
      ...prev,
      selectedFields: prev.selectedFields.includes(field)
        ? prev.selectedFields.filter(f => f !== field)
        : [...prev.selectedFields, field]
    }));
  };

  const handleSaveAndGenerate = async (e) => {
    e.preventDefault();
    if (reportData.selectedFields.length === 0) {
      setError('Please select at least one field for the report.');
      return;
    }

    setLoading(true);
    setError('');
    setSuccess('');
    setGeneratedData(null);

    try {
      // 1. Save Report Definition
      const savedReport = await saveCustomReport(reportData);
      setActiveReportId(savedReport.id);
      
      // 2. Generate Report Data
      const data = await generateCustomReport(savedReport.id);
      setGeneratedData(data);
      setSuccess('Custom report generated successfully.');
    } catch (err) {
      console.error(err);
      setError('Failed to generate custom report. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const downloadBlob = (blob, filename) => {
    const url = window.URL.createObjectURL(new Blob([blob]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    link.remove();
  };

  const handleExport = async (format) => {
    if (!activeReportId) return;
    setLoading(true);
    try {
      const blob = await exportCustomReport(activeReportId, format);
      const ext = format === 'EXCEL' ? 'xlsx' : format.toLowerCase();
      downloadBlob(blob, `custom_report_${activeReportId}.${ext}`);
    } catch (err) {
      console.error(err);
      setError(`Failed to export report as ${format}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <h3 style={{ margin: 0, color: 'var(--text-primary)' }}>Custom Report Builder</h3>
      </div>

      {error && <div className="error-message" style={{ marginBottom: '24px' }}>{error}</div>}
      {success && <div className="success-message" style={{ marginBottom: '24px' }}>{success}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: '24px' }}>
        
        {/* Report Builder Form */}
        <div className="chart-card">
          <h4 style={{ margin: '0 0 16px 0' }}>Report Definition</h4>
          <form onSubmit={handleSaveAndGenerate}>
            <div className="form-group" style={{ marginBottom: '16px' }}>
              <label style={{ display: 'block', marginBottom: '8px', color: 'var(--text-secondary)' }}>Report Name</label>
              <input 
                type="text" 
                className="filter-control" 
                required 
                value={reportData.name}
                onChange={e => setReportData({...reportData, name: e.target.value})}
                placeholder="e.g. Active Loans Summary"
                style={{ width: '100%' }}
              />
            </div>
            
            <div className="form-group" style={{ marginBottom: '16px' }}>
              <label style={{ display: 'block', marginBottom: '8px', color: 'var(--text-secondary)' }}>Description</label>
              <textarea 
                className="filter-control" 
                value={reportData.description}
                onChange={e => setReportData({...reportData, description: e.target.value})}
                style={{ width: '100%', minHeight: '80px', resize: 'vertical' }}
              />
            </div>

            <div className="form-group" style={{ marginBottom: '24px' }}>
              <label style={{ display: 'block', marginBottom: '8px', color: 'var(--text-secondary)' }}>Select Columns</label>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                {AVAILABLE_FIELDS.map(field => (
                  <label key={field} style={{ display: 'flex', alignItems: 'center', gap: '8px', cursor: 'pointer' }}>
                    <input 
                      type="checkbox" 
                      checked={reportData.selectedFields.includes(field)}
                      onChange={() => handleFieldToggle(field)}
                    />
                    <span>{field}</span>
                  </label>
                ))}
              </div>
            </div>

            <button type="submit" className="btn-primary" disabled={loading} style={{ width: '100%', display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '8px' }}>
              <MdPlayArrow /> {loading && !generatedData ? 'Generating...' : 'Generate Report'}
            </button>
          </form>
        </div>

        {/* Generated Report View */}
        <div className="chart-card" style={{ display: 'flex', flexDirection: 'column' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
            <h4 style={{ margin: 0, display: 'flex', alignItems: 'center', gap: '8px' }}>
              <MdViewList color="var(--primary-color)" /> Data Preview
            </h4>
            {activeReportId && (
              <div style={{ display: 'flex', gap: '8px' }}>
                <button className="secondary-btn" onClick={() => handleExport('CSV')} disabled={loading} style={{ display: 'flex', alignItems: 'center', gap: '4px', padding: '6px 12px' }}>
                  <MdTableChart /> CSV
                </button>
                <button className="secondary-btn" onClick={() => handleExport('EXCEL')} disabled={loading} style={{ display: 'flex', alignItems: 'center', gap: '4px', padding: '6px 12px' }}>
                  <MdTableChart /> Excel
                </button>
                <button className="secondary-btn" onClick={() => handleExport('PDF')} disabled={loading} style={{ display: 'flex', alignItems: 'center', gap: '4px', padding: '6px 12px', color: '#ef4444', borderColor: '#ef4444' }}>
                  <MdPictureAsPdf /> PDF
                </button>
              </div>
            )}
          </div>

          {!generatedData ? (
            <div style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center', color: 'var(--text-secondary)', background: '#f8fafc', borderRadius: '8px', minHeight: '300px' }}>
              Configure and generate a report to see preview.
            </div>
          ) : generatedData.length === 0 ? (
            <div style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center', color: 'var(--text-secondary)', background: '#f8fafc', borderRadius: '8px', minHeight: '300px' }}>
              No data matched the report criteria.
            </div>
          ) : (
            <div style={{ overflowX: 'auto', flex: 1 }}>
              <table className="data-table" style={{ width: '100%' }}>
                <thead>
                  <tr>
                    {reportData.selectedFields.map(field => (
                      <th key={field}>{field}</th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {generatedData.map((row, index) => (
                    <tr key={index}>
                      {reportData.selectedFields.map(field => (
                        <td key={`${index}-${field}`}>{row[field] !== null ? String(row[field]) : ''}</td>
                      ))}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

      </div>
    </div>
  );
};

export default CustomReportsView;
