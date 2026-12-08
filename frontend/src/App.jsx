import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { useAuth } from './hooks/useAuth';

// Layouts
import MainLayout from './components/layout/MainLayout';
import AuthLayout from './components/layout/AuthLayout';

import Login from './pages/auth/Login';
import Dashboard from './pages/dashboard/Dashboard';
import MyRecoveryPlans from './pages/dashboard/MyRecoveryPlans';
import BorrowerList from './pages/borrowers/BorrowerList';
import BorrowerForm from './pages/borrowers/BorrowerForm';
import BorrowerProfile from './pages/borrowers/BorrowerProfile';

import LoanApplicationList from './pages/loans/LoanApplicationList';
import LoanApplicationForm from './pages/loans/LoanApplicationForm';
import LoanApplicationDetails from './pages/loans/LoanApplicationDetails';
import LoanList from './pages/loans/LoanList';
import LoanDetails from './pages/loans/LoanDetails';

import GroupList from './pages/groups/GroupList';
import GroupForm from './pages/groups/GroupForm';
import AccountingDashboard from './pages/accounting/AccountingDashboard';
import GroupDetails from './pages/groups/GroupDetails';

import CollectionDashboard from './pages/collections/CollectionDashboard';
import FieldCollectionSheet from './pages/collections/FieldCollectionSheet';
import LoanRepayment from './pages/collections/LoanRepayment';
import DisbursementDashboard from './pages/disbursements/DisbursementDashboard';
import AnalyticsDashboard from './pages/analytics/AnalyticsDashboard';

import UserManagement from './pages/management/UserManagement';
import BranchManagement from './pages/management/BranchManagement';
import OfficerPerformance from './pages/management/OfficerPerformance';
import BranchAudits from './pages/management/BranchAudits';
import ActivityFeed from './pages/communication/ActivityFeed';
import SmsCenter from './pages/communication/SmsCenter';
import LegalNotices from './pages/communication/LegalNotices';
import LoanProducts from './pages/settings/LoanProducts';
import IncentiveConfig from './pages/settings/IncentiveConfig';
import BranchOperations from './pages/settings/BranchOperations';
import InsuranceDashboard from './pages/insurance/InsuranceDashboard';
import FieldOpsDashboard from './pages/field-ops/FieldOpsDashboard';

// Protected Route Component
const ProtectedRoute = ({ children, allowedRoles }) => {
  const { user, loading } = useAuth();

  if (loading) {
    return <div className="flex h-screen items-center justify-center">Loading...</div>;
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to="/dashboard" replace />; // or an unauthorized page
  }

  return children;
};

const App = () => {
  return (
    <AuthProvider>
      <Router>
        <Routes>


          {/* Public Routes */}
          <Route element={<AuthLayout />}>
            <Route path="/login" element={<Login />} />
          </Route>

          {/* Protected Routes */}
          <Route element={<ProtectedRoute><MainLayout /></ProtectedRoute>}>
            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="/dashboard" element={<Dashboard />} />
            <Route 
              path="/recovery-plans" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <MyRecoveryPlans />
                </ProtectedRoute>
              } 
            />
            
            {/* Borrowers (Accessible by LOAN_OFFICER, BRANCH_MANAGER, ADMIN) */}
            <Route 
              path="/borrowers" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <BorrowerList />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/borrowers/new" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <BorrowerForm />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/borrowers/:id" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN']}>
                  <BorrowerProfile />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/borrowers/:id/edit" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <BorrowerForm />
                </ProtectedRoute>
              }
            />
            
            {/* Loan Applications */}
            <Route 
              path="/loan-applications" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN']}>
                  <LoanApplicationList />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/loan-applications/new" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <LoanApplicationForm />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/loan-applications/:id" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN']}>
                  <LoanApplicationDetails />
                </ProtectedRoute>
              } 
            />

            {/* Loans */}
            <Route 
              path="/loans" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN']}>
                  <LoanList />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/loans/:id" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN']}>
                  <LoanDetails />
                </ProtectedRoute>
              } 
            />
            
            {/* Groups */}
            <Route 
              path="/groups" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <GroupList />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/groups/new" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <GroupForm />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/groups/:id" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN']}>
                  <GroupDetails />
                </ProtectedRoute>
              } 
            />
            
            {/* Collections */}
            <Route 
              path="/collections" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <CollectionDashboard />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/collections/field" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <FieldCollectionSheet />
                </ProtectedRoute>
              } 
            />
            <Route 
              path="/collections/direct" 
              element={
                <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
                  <LoanRepayment />
                </ProtectedRoute>
              } 
            />
            
            {/* Insurance */}
            <Route 
              path="/insurance" 
              element={
                <ProtectedRoute allowedRoles={['ADMIN', 'BRANCH_MANAGER']}>
                  <InsuranceDashboard />
                </ProtectedRoute>
              } 
            />

            {/* Field Operations */}
            <Route 
              path="/field-ops" 
              element={
                <ProtectedRoute allowedRoles={['ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER']}>
                  <FieldOpsDashboard />
                </ProtectedRoute>
              } 
            />

            {/* Accounting Routes */}
            <Route path="/accounting" element={
              <ProtectedRoute allowedRoles={['ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER']}>
                <AccountingDashboard />
              </ProtectedRoute>
            } />
          </Route>
          
          {/* Disbursements */}
          <Route path="/disbursements" element={
            <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN']}>
              <DisbursementDashboard />
            </ProtectedRoute>
          } />

          {/* Analytics */}
          <Route path="/analytics" element={
            <ProtectedRoute allowedRoles={['LOAN_OFFICER', 'BRANCH_MANAGER', 'COMPLIANCE', 'ADMIN']}>
              <AnalyticsDashboard />
            </ProtectedRoute>
          } />

          {/* Management */}
          <Route path="/management">
            <Route path="" element={<Navigate to="/management/users" replace />} />
            <Route path="users" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <UserManagement />
              </ProtectedRoute>
            } />
            <Route path="branches/:id/audits" element={
              <ProtectedRoute allowedRoles={['ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER']}>
                <BranchAudits />
              </ProtectedRoute>
            } />
            <Route path="performance" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <BranchManagement />
              </ProtectedRoute>
            } />
            <Route path="branches" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <BranchManagement />
              </ProtectedRoute>
            } />
            <Route path="officers" element={
              <ProtectedRoute allowedRoles={['ADMIN', 'BRANCH_MANAGER']}>
                <OfficerPerformance />
              </ProtectedRoute>
            } />
          </Route>
            
          {/* Communication Routes */}
          <Route path="/communication/activity" element={
            <ProtectedRoute allowedRoles={['ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE']}>
              <ActivityFeed />
            </ProtectedRoute>
          } />
          <Route path="/communication/sms" element={
            <ProtectedRoute allowedRoles={['ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER']}>
              <SmsCenter />
            </ProtectedRoute>
          } />
          <Route path="/communication/legal-notices" element={
            <ProtectedRoute allowedRoles={['ADMIN', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE']}>
              <LegalNotices />
            </ProtectedRoute>
          } />

          {/* Settings & System Admin Routes */}
          <Route path="/settings/loan-products" element={
            <ProtectedRoute allowedRoles={['ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER', 'LOAN_OFFICER', 'CREDIT_COMMITTEE']}>
              <LoanProducts />
            </ProtectedRoute>
          } />
          <Route path="/settings/incentives" element={
            <ProtectedRoute allowedRoles={['ADMIN', 'BRANCH_MANAGER']}>
              <IncentiveConfig />
            </ProtectedRoute>
          } />
          <Route path="/settings/branch-operations" element={
            <ProtectedRoute allowedRoles={['ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER']}>
              <BranchOperations />
            </ProtectedRoute>
          } />

          {/* Fallback route */}
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
};

export default App;
