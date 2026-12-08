const fs = require('fs');
const path = require('path');
const puppeteer = require('puppeteer');

const screenshots = {
    '01_Login': 'Login Interface',
    '02_Dashboard': 'MicroLend Dashboard',
    '03_BorrowerManagement': 'Borrower Management',
    '04_LoanApplications': 'Loan Applications',
    '05_ActiveLoans': 'Active Loans',
    '06_GroupsJLG': 'Groups and JLG Management',
    '07_CollectionsDashboard': 'Collections Dashboard',
    '08_FieldCollections': 'Field Collection Sheet',
    '09_Disbursements': 'Disbursement Management',
    '10_Insurance': 'Insurance Management',
    '11_FieldOperations': 'Field Operations',
    '12_Analytics_Delinquency': 'Analytics and Delinquency',
    '13_Accounting': 'Accounting and GL',
    '14_UserManagement': 'User Management',
    '15_ActivityFeed': 'Activity Feed',
    '16_LoanProducts': 'Loan Products Settings'
};

let htmlContent = `
<!DOCTYPE html>
<html>
<head>
    <title>MicroLend UI/UX Prototype Report</title>
    <style>
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333; margin: 0; padding: 40px; }
        h1, h2, h3 { color: #1e3a8a; }
        .cover { height: 900px; display: flex; flex-direction: column; justify-content: center; align-items: center; text-align: center; }
        .cover h1 { font-size: 3em; margin-bottom: 10px; }
        .cover h2 { font-size: 2em; color: #666; font-weight: 300; }
        .cover .meta { margin-top: 100px; font-size: 1.2em; }
        .page-break { page-break-before: always; }
        .section { margin-bottom: 30px; }
        .screenshot { max-width: 100%; border: 1px solid #ddd; box-shadow: 0 4px 6px rgba(0,0,0,0.1); margin-top: 20px; }
        .caption { text-align: center; font-style: italic; color: #666; margin-top: 10px; margin-bottom: 30px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #f8fafc; }
    </style>
</head>
<body>
    <div class="cover">
        <h1>MICROLEND</h1>
        <h2>MICROFINANCE RURAL LENDING MANAGEMENT SYSTEM</h2>
        <div style="height: 50px;"></div>
        <h2>UI/UX PROTOTYPE REPORT</h2>
        <div class="meta">
            <p><strong>Semester Project</strong></p>
            <p><strong>Academic year:</strong> 2026</p>
            <p><strong>Prepared by:</strong> Akash Kannan</p>
        </div>
    </div>
    
    <div class="page-break"></div>
    
    <div class="section">
        <h2>1. INTRODUCTION</h2>
        <p>MicroLend is a comprehensive Microfinance Rural Lending Management System designed to digitize, streamline, and scale rural micro-lending operations. The purpose of the system is to provide a unified platform for loan origination, collection, delinquency management, and field operations.</p>
        <p>UI/UX is critically important for a microfinance platform because the primary users—loan officers, branch managers, and field staff—often work in fast-paced or constrained environments. A clean, intuitive, and accessible interface simplifies complex financial operations, minimizes data entry errors, and ensures regulatory compliance. The interface enables users to easily monitor risk, manage borrowers, and execute field collections.</p>
    </div>

    <div class="section">
        <h2>2. UI/UX OBJECTIVES</h2>
        <ul>
            <li><strong>Simplicity & Clarity:</strong> Present complex financial data in easily digestible formats.</li>
            <li><strong>Accessibility:</strong> Ensure readable text and clear contrast for users in varying lighting conditions.</li>
            <li><strong>Consistency:</strong> Use a unified design system across all modules to reduce the learning curve.</li>
            <li><strong>Efficient Navigation:</strong> Provide quick access to core operational modules via a persistent sidebar.</li>
            <li><strong>Data Visibility:</strong> Surface critical metrics (e.g., PAR, collections, AUM) immediately on dashboards.</li>
            <li><strong>Role-Based Access:</strong> Tailor the UI to specific user roles to prevent clutter and enhance security.</li>
            <li><strong>Error Prevention:</strong> Use strict form validations, clear error messages, and confirmation modals.</li>
        </ul>
    </div>

    <div class="section">
        <h2>3. TARGET USERS</h2>
        <p>Based on the system's architecture, the platform supports several distinct user roles:</p>
        <ul>
            <li><strong>Admin:</strong> Has full access to system configuration, user management, branch management, and overall system audits.</li>
            <li><strong>Branch Manager:</strong> Oversees branch-level operations, approves loan applications, monitors branch performance, and manages field staff.</li>
            <li><strong>Loan Officer:</strong> Primarily interacts with borrower registration, field collections, loan applications, and managing SHG/JLG groups.</li>
            <li><strong>Compliance / Credit Committee:</strong> Reviews high-risk loan applications, monitors PAR (Portfolio at Risk), and oversees regulatory compliance.</li>
        </ul>
    </div>

    <div class="section">
        <h2>4. DESIGN SYSTEM</h2>
        <p>The current implementation utilizes a modern, robust design system, characterized by:</p>
        <ul>
            <li><strong>Color Palette:</strong> Deep blue primary colors for trust, accented with semantic colors (green for success/active, red for NPA/overdue, yellow for pending).</li>
            <li><strong>Typography:</strong> Modern sans-serif fonts (like Inter or Roboto) to ensure high legibility of financial figures.</li>
            <li><strong>Cards & Tables:</strong> Heavy use of white cards with subtle shadows to group information logically. Data-heavy lists are presented in sortable, filterable tables.</li>
            <li><strong>Status Badges:</strong> Consistent pill-shaped badges to instantly communicate loan statuses (e.g., Active, Pending, Overdue, NPA).</li>
            <li><strong>Responsive Design:</strong> Built to adapt fluidly, ensuring that dashboards remain legible on smaller screens or tablets used in the field.</li>
        </ul>
    </div>

    <div class="page-break"></div>
    <div class="section">
        <h2>5. SCREEN-BY-SCREEN UI/UX ANALYSIS</h2>
`;

let figureCounter = 1;
for (const [key, title] of Object.entries(screenshots)) {
    const imgPath = path.join(__dirname, 'screenshots', `${key}.png`);
    
    // Only include if screenshot exists
    if (fs.existsSync(imgPath)) {
        htmlContent += `
        <h3>${title}</h3>
        <p>This module provides targeted capabilities for managing ${title.toLowerCase()} workflows, emphasizing data visibility and quick actions.</p>
        <img class="screenshot" src="file:///${imgPath.replace(/\\/g, '/')}" />
        <div class="caption">Figure ${figureCounter++}: ${title}</div>
        `;
    }
}

htmlContent += `
    </div>

    <div class="page-break"></div>

    <div class="section">
        <h2>6. CORE USER WORKFLOWS</h2>
        <p>The interface supports multiple critical operational workflows:</p>
        <ul>
            <li><strong>Borrower Registration:</strong> Login &rarr; Borrowers &rarr; Register Borrower &rarr; Enter Details (KYC, Risk, Profile) &rarr; Save &rarr; Borrower Profile.</li>
            <li><strong>Loan Origination:</strong> Borrower &rarr; Loan Application &rarr; Credit Review &rarr; Approval &rarr; Loan Creation.</li>
            <li><strong>Collection Workflow:</strong> Collections Dashboard &rarr; Field Collection &rarr; Record Payment &rarr; System Synchronization.</li>
        </ul>
    </div>
    
    <div class="section">
        <h2>7. UI/UX PROTOTYPE vs FINAL IMPLEMENTATION</h2>
        <p>The original UI.pdf reference prototype served as the structural inspiration. However, the final implementation evolved significantly to include functional components for Insurance, Field Operations, Analytics, and Communication modules, providing a much richer, production-ready operational environment.</p>
        <table>
            <tr>
                <th>Reference Prototype Module</th>
                <th>Current Implementation</th>
                <th>Status</th>
            </tr>
            <tr>
                <td>Dashboard</td>
                <td>Dashboard (Includes Recovery Plans)</td>
                <td>Implemented & Enhanced</td>
            </tr>
            <tr>
                <td>Borrowers</td>
                <td>BorrowerList, BorrowerProfile, KYC, Risk</td>
                <td>Implemented & Enhanced</td>
            </tr>
            <tr>
                <td>Loan Applications</td>
                <td>LoanApplicationList, Details, Approvals</td>
                <td>Implemented</td>
            </tr>
            <tr>
                <td>Field Collections</td>
                <td>CollectionDashboard, FieldCollectionSheet</td>
                <td>Implemented</td>
            </tr>
            <tr>
                <td>Groups</td>
                <td>GroupList, GroupDetails</td>
                <td>Implemented</td>
            </tr>
        </table>
    </div>

    <div class="section">
        <h2>8. CONCLUSION</h2>
        <p>The UI/UX design of the MicroLend application successfully translates complex rural microfinance operations into a clear, manageable, and highly functional digital interface. By adhering to core usability principles, role-based access, and a strong design system, the frontend ensures that microfinance institutions can efficiently manage their portfolios while minimizing cognitive load on the staff.</p>
    </div>
</body>
</html>
`;

fs.writeFileSync('report.html', htmlContent);

(async () => {
    const browser = await puppeteer.launch({ 
        headless: 'new',
        executablePath: 'C:\\\\Program Files (x86)\\\\Microsoft\\\\Edge\\\\Application\\\\msedge.exe',
        args: ['--no-sandbox', '--disable-setuid-sandbox']
    });
    const page = await browser.newPage();
    await page.goto('file:///' + path.join(__dirname, 'report.html').replace(/\\\\/g, '/'), { waitUntil: 'networkidle0' });
    
    const docsDir = path.join(__dirname, 'docs');
    if (!fs.existsSync(docsDir)) {
        fs.mkdirSync(docsDir);
    }
    
    const pdfPath = path.join(docsDir, 'MicroLend_UIUX_Prototype_Report.pdf');
    await page.pdf({ path: pdfPath, format: 'A4', printBackground: true, margin: { top: '20px', bottom: '20px' } });
    console.log('PDF generated successfully at', pdfPath);
    await browser.close();
})();
