import React, { useState, useEffect } from 'react';
import { accountingApi } from '../../api/accountingApi';
import './AccountingDashboard.css';
import { FiDollarSign, FiActivity, FiBriefcase, FiBarChart2 } from 'react-icons/fi';

const AccountingDashboard = () => {
    const [accounts, setAccounts] = useState([]);
    const [journalEntries, setJournalEntries] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [activeTab, setActiveTab] = useState('overview');

    useEffect(() => {
        const fetchAccountingData = async () => {
            try {
                setLoading(true);
                const [accountsRes, entriesRes] = await Promise.all([
                    accountingApi.getAccounts(),
                    accountingApi.getJournalEntries()
                ]);
                setAccounts(accountsRes.data);
                setJournalEntries(entriesRes.data);
            } catch (err) {
                console.error('Error fetching accounting data:', err);
                setError('Failed to load accounting data. Please try again.');
            } finally {
                setLoading(false);
            }
        };

        fetchAccountingData();
    }, []);

    // Helper: calculate balances
    const calculateAccountBalances = () => {
        const balances = {};
        accounts.forEach(acc => {
            balances[acc.accountId] = { ...acc, totalDebit: 0, totalCredit: 0, balance: 0 };
        });

        journalEntries.forEach(entry => {
            entry.lines.forEach(line => {
                if (balances[line.accountId]) {
                    balances[line.accountId].totalDebit += line.debitAmount;
                    balances[line.accountId].totalCredit += line.creditAmount;
                }
            });
        });

        Object.values(balances).forEach(acc => {
            if (['ASSET', 'EXPENSE'].includes(acc.accountType)) {
                acc.balance = acc.totalDebit - acc.totalCredit;
            } else {
                acc.balance = acc.totalCredit - acc.totalDebit;
            }
        });

        return balances;
    };

    const formatCurrency = (amount) => {
        return new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR'
        }).format(amount);
    };

    const renderOverview = (balances) => {
        const balancesArr = Object.values(balances);
        const totalAssets = balancesArr.filter(a => a.accountType === 'ASSET').reduce((sum, a) => sum + a.balance, 0);
        const totalRevenue = balancesArr.filter(a => a.accountType === 'REVENUE').reduce((sum, a) => sum + a.balance, 0);
        const totalExpense = balancesArr.filter(a => a.accountType === 'EXPENSE').reduce((sum, a) => sum + a.balance, 0);
        const netProfit = totalRevenue - totalExpense;

        return (
            <div className="accounting-overview">
                <div className="summary-cards">
                    <div className="summary-card">
                        <div className="card-icon blue"><FiBriefcase /></div>
                        <div className="card-content">
                            <h3>Total Assets</h3>
                            <p>{formatCurrency(totalAssets)}</p>
                        </div>
                    </div>
                    <div className="summary-card">
                        <div className="card-icon green"><FiActivity /></div>
                        <div className="card-content">
                            <h3>Total Revenue</h3>
                            <p>{formatCurrency(totalRevenue)}</p>
                        </div>
                    </div>
                    <div className="summary-card">
                        <div className="card-icon orange"><FiBarChart2 /></div>
                        <div className="card-content">
                            <h3>Total Expenses</h3>
                            <p>{formatCurrency(totalExpense)}</p>
                        </div>
                    </div>
                    <div className="summary-card">
                        <div className="card-icon purple"><FiDollarSign /></div>
                        <div className="card-content">
                            <h3>Net Profit/Loss</h3>
                            <p className={netProfit >= 0 ? 'profit' : 'loss'}>{formatCurrency(netProfit)}</p>
                        </div>
                    </div>
                </div>

                <div className="recent-activity-section">
                    <h3>Recent Journal Entries</h3>
                    {journalEntries.length === 0 ? (
                        <p className="empty-state">No journal entries recorded yet.</p>
                    ) : (
                        <div className="table-responsive">
                            <table className="data-table">
                                <thead>
                                    <tr>
                                        <th>Date</th>
                                        <th>Reference Type</th>
                                        <th>Description</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {journalEntries.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)).slice(0, 5).map(entry => (
                                        <tr key={entry.entryId}>
                                            <td>{new Date(entry.entryDate).toLocaleDateString()}</td>
                                            <td><span className="badge">{entry.referenceType}</span></td>
                                            <td>{entry.description}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            </div>
        );
    };

    const renderChartOfAccounts = (balances) => {
        return (
            <div className="chart-of-accounts">
                <div className="table-responsive">
                    <table className="data-table">
                        <thead>
                            <tr>
                                <th>Account Code</th>
                                <th>Account Name</th>
                                <th>Type</th>
                                <th>Total Debit</th>
                                <th>Total Credit</th>
                                <th>Current Balance</th>
                            </tr>
                        </thead>
                        <tbody>
                            {Object.values(balances).sort((a, b) => a.accountCode.localeCompare(b.accountCode)).map(acc => (
                                <tr key={acc.accountId}>
                                    <td>{acc.accountCode}</td>
                                    <td><strong>{acc.accountName}</strong></td>
                                    <td><span className={`badge type-${acc.accountType.toLowerCase()}`}>{acc.accountType}</span></td>
                                    <td>{formatCurrency(acc.totalDebit)}</td>
                                    <td>{formatCurrency(acc.totalCredit)}</td>
                                    <td className={acc.balance < 0 ? 'negative-balance' : ''}>{formatCurrency(acc.balance)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            </div>
        );
    };

    const renderJournalEntries = () => {
        return (
            <div className="journal-entries-list">
                {journalEntries.length === 0 ? (
                    <p className="empty-state">No journal entries found.</p>
                ) : (
                    journalEntries.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)).map(entry => (
                        <div key={entry.entryId} className="journal-entry-card">
                            <div className="entry-header">
                                <div>
                                    <span className="entry-date">{new Date(entry.entryDate).toLocaleDateString()}</span>
                                    <span className="badge ref-type">{entry.referenceType}</span>
                                </div>
                                <div className="entry-ref">Ref: {entry.referenceId.substring(0, 8)}</div>
                            </div>
                            <div className="entry-description">{entry.description}</div>
                            <table className="entry-lines-table">
                                <thead>
                                    <tr>
                                        <th>Account</th>
                                        <th className="amount-col">Debit</th>
                                        <th className="amount-col">Credit</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {entry.lines.map(line => (
                                        <tr key={line.lineId}>
                                            <td>{line.accountCode} - {line.accountName}</td>
                                            <td className="amount-col">{line.debitAmount > 0 ? formatCurrency(line.debitAmount) : '-'}</td>
                                            <td className="amount-col">{line.creditAmount > 0 ? formatCurrency(line.creditAmount) : '-'}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    ))
                )}
            </div>
        );
    };

    const renderTrialBalance = (balances) => {
        const balancesArr = Object.values(balances);
        const totalDebit = balancesArr.reduce((sum, a) => sum + a.totalDebit, 0);
        const totalCredit = balancesArr.reduce((sum, a) => sum + a.totalCredit, 0);
        const isBalanced = Math.abs(totalDebit - totalCredit) < 0.01;

        return (
            <div className="trial-balance">
                <div className={`balance-status ${isBalanced ? 'balanced' : 'unbalanced'}`}>
                    {isBalanced ? 'Books are Balanced' : 'Books are Unbalanced!'}
                </div>
                <div className="table-responsive">
                    <table className="data-table">
                        <thead>
                            <tr>
                                <th>Account</th>
                                <th className="amount-col">Debit Balance</th>
                                <th className="amount-col">Credit Balance</th>
                            </tr>
                        </thead>
                        <tbody>
                            {balancesArr.sort((a, b) => a.accountCode.localeCompare(b.accountCode)).map(acc => {
                                const isDebit = ['ASSET', 'EXPENSE'].includes(acc.accountType);
                                let debitBal = 0;
                                let creditBal = 0;
                                if (acc.balance > 0) {
                                    if (isDebit) debitBal = acc.balance;
                                    else creditBal = acc.balance;
                                } else if (acc.balance < 0) {
                                    if (isDebit) creditBal = Math.abs(acc.balance);
                                    else debitBal = Math.abs(acc.balance);
                                }
                                
                                if (debitBal === 0 && creditBal === 0) return null;

                                return (
                                    <tr key={acc.accountId}>
                                        <td>{acc.accountCode} - {acc.accountName}</td>
                                        <td className="amount-col">{debitBal > 0 ? formatCurrency(debitBal) : ''}</td>
                                        <td className="amount-col">{creditBal > 0 ? formatCurrency(creditBal) : ''}</td>
                                    </tr>
                                )
                            })}
                        </tbody>
                        <tfoot>
                            <tr>
                                <th>Total</th>
                                <th className="amount-col">{formatCurrency(totalDebit)}</th>
                                <th className="amount-col">{formatCurrency(totalCredit)}</th>
                            </tr>
                        </tfoot>
                    </table>
                </div>
            </div>
        );
    };

    const renderFinancialStatements = (balances) => {
        const balancesArr = Object.values(balances);
        const revenues = balancesArr.filter(a => a.accountType === 'REVENUE' && a.balance !== 0);
        const expenses = balancesArr.filter(a => a.accountType === 'EXPENSE' && a.balance !== 0);
        
        const totalRevenue = revenues.reduce((sum, a) => sum + a.balance, 0);
        const totalExpense = expenses.reduce((sum, a) => sum + a.balance, 0);
        const netIncome = totalRevenue - totalExpense;

        const assets = balancesArr.filter(a => a.accountType === 'ASSET' && a.balance !== 0);
        const liabilities = balancesArr.filter(a => a.accountType === 'LIABILITY' && a.balance !== 0);
        const equity = balancesArr.filter(a => a.accountType === 'EQUITY' && a.balance !== 0);

        const totalAssets = assets.reduce((sum, a) => sum + a.balance, 0);
        const totalLiabilities = liabilities.reduce((sum, a) => sum + a.balance, 0);
        const totalEquity = equity.reduce((sum, a) => sum + a.balance, 0) + netIncome; // Retained earnings

        return (
            <div className="financial-statements">
                <div className="statement-card">
                    <h3>Profit & Loss Statement</h3>
                    <div className="statement-section">
                        <h4>Revenues</h4>
                        {revenues.map(r => (
                            <div key={r.accountId} className="statement-line">
                                <span>{r.accountName}</span>
                                <span>{formatCurrency(r.balance)}</span>
                            </div>
                        ))}
                        <div className="statement-total">
                            <span>Total Revenue</span>
                            <span>{formatCurrency(totalRevenue)}</span>
                        </div>
                    </div>
                    <div className="statement-section">
                        <h4>Expenses</h4>
                        {expenses.map(e => (
                            <div key={e.accountId} className="statement-line">
                                <span>{e.accountName}</span>
                                <span>{formatCurrency(e.balance)}</span>
                            </div>
                        ))}
                        <div className="statement-total">
                            <span>Total Expenses</span>
                            <span>{formatCurrency(totalExpense)}</span>
                        </div>
                    </div>
                    <div className="statement-net">
                        <span>Net Profit/Loss</span>
                        <span className={netIncome >= 0 ? 'profit' : 'loss'}>{formatCurrency(netIncome)}</span>
                    </div>
                </div>

                <div className="statement-card">
                    <h3>Balance Sheet</h3>
                    <div className="statement-section">
                        <h4>Assets</h4>
                        {assets.map(a => (
                            <div key={a.accountId} className="statement-line">
                                <span>{a.accountName}</span>
                                <span>{formatCurrency(a.balance)}</span>
                            </div>
                        ))}
                        <div className="statement-total">
                            <span>Total Assets</span>
                            <span>{formatCurrency(totalAssets)}</span>
                        </div>
                    </div>
                    <div className="statement-section">
                        <h4>Liabilities & Equity</h4>
                        {liabilities.map(l => (
                            <div key={l.accountId} className="statement-line">
                                <span>{l.accountName}</span>
                                <span>{formatCurrency(l.balance)}</span>
                            </div>
                        ))}
                        {equity.map(eq => (
                            <div key={eq.accountId} className="statement-line">
                                <span>{eq.accountName}</span>
                                <span>{formatCurrency(eq.balance)}</span>
                            </div>
                        ))}
                        <div className="statement-line">
                            <span>Retained Earnings (Net Income)</span>
                            <span>{formatCurrency(netIncome)}</span>
                        </div>
                        <div className="statement-total">
                            <span>Total Liabilities & Equity</span>
                            <span>{formatCurrency(totalLiabilities + totalEquity)}</span>
                        </div>
                    </div>
                </div>
            </div>
        );
    };

    if (loading) return <div className="loading-state">Loading accounting data...</div>;
    if (error) return <div className="error-state">{error}</div>;

    const balances = calculateAccountBalances();

    return (
        <div className="accounting-dashboard">
            <div className="dashboard-header">
                <h2>General Ledger & Accounting</h2>
                <p>View real-time financial tracking and double-entry ledgers.</p>
            </div>

            <div className="accounting-tabs">
                <button className={activeTab === 'overview' ? 'active' : ''} onClick={() => setActiveTab('overview')}>Overview</button>
                <button className={activeTab === 'coa' ? 'active' : ''} onClick={() => setActiveTab('coa')}>Chart of Accounts</button>
                <button className={activeTab === 'journals' ? 'active' : ''} onClick={() => setActiveTab('journals')}>Journal Entries</button>
                <button className={activeTab === 'trial' ? 'active' : ''} onClick={() => setActiveTab('trial')}>Trial Balance</button>
                <button className={activeTab === 'statements' ? 'active' : ''} onClick={() => setActiveTab('statements')}>Financial Statements</button>
            </div>

            <div className="tab-content">
                {activeTab === 'overview' && renderOverview(balances)}
                {activeTab === 'coa' && renderChartOfAccounts(balances)}
                {activeTab === 'journals' && renderJournalEntries()}
                {activeTab === 'trial' && renderTrialBalance(balances)}
                {activeTab === 'statements' && renderFinancialStatements(balances)}
            </div>
        </div>
    );
};

export default AccountingDashboard;
