import puppeteer from 'puppeteer';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const screenshotDir = path.join(__dirname, 'screenshots');
if (!fs.existsSync(screenshotDir)) {
    fs.mkdirSync(screenshotDir);
}

const routes = [
    { path: '/login', name: '01_Login' },
    { path: '/dashboard', name: '02_Dashboard' },
    { path: '/borrowers', name: '03_BorrowerManagement' },
    { path: '/loan-applications', name: '04_LoanApplications' },
    { path: '/loans', name: '05_ActiveLoans' },
    { path: '/groups', name: '06_GroupsJLG' },
    { path: '/collections', name: '07_CollectionsDashboard' },
    { path: '/collections/field', name: '08_FieldCollections' },
    { path: '/disbursements', name: '09_Disbursements' },
    { path: '/insurance', name: '10_Insurance' },
    { path: '/field-ops', name: '11_FieldOperations' },
    { path: '/analytics', name: '12_Analytics_Delinquency' },
    { path: '/accounting', name: '13_Accounting' },
    { path: '/management/users', name: '14_UserManagement' },
    { path: '/communication/activity', name: '15_ActivityFeed' },
    { path: '/settings/loan-products', name: '16_LoanProducts' }
];

(async () => {
    const browser = await puppeteer.launch({ 
        headless: 'new',
        executablePath: 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
        args: ['--no-sandbox', '--disable-setuid-sandbox', '--window-size=1280,800']
    });
    const page = await browser.newPage();
    await page.setViewport({ width: 1280, height: 800 });

    // 1. Go to login page
    await page.goto('http://localhost:5173/login', { waitUntil: 'networkidle0', timeout: 10000 });
    await new Promise(r => setTimeout(r, 1000));
    await page.screenshot({ path: path.join(screenshotDir, '01_Login.png') });
    console.log('Saved screenshot for 01_Login');

    // 2. Perform Login
    const usernameSelector = 'input[type="text"], input[name="username"], input[type="email"]';
    const passwordSelector = 'input[type="password"], input[name="password"]';
    
    await page.waitForSelector(usernameSelector, { timeout: 10000 });
    
    // Type directly using puppeteer to trigger React events properly
    await page.type(usernameSelector, 'admin');
    await page.type(passwordSelector, 'admin123');
    
    // Click submit
    const submitSelector = 'button[type="submit"]';
    try {
        await page.click(submitSelector);
    } catch(e) {
        // Fallback to evaluating click if button isn't easily found by type="submit"
        await page.evaluate(() => {
            const btn = Array.from(document.querySelectorAll('button')).find(b => b.innerText.toLowerCase().includes('log'));
            if (btn) btn.click();
        });
    }

    // Wait for navigation
    await page.waitForNavigation({ waitUntil: 'networkidle0', timeout: 10000 }).catch(e => console.log('Navigation wait timeout'));
    await new Promise(r => setTimeout(r, 2000));

    for (const route of routes) {
        if (route.name === '01_Login') continue;

        try {
            await page.goto(`http://localhost:5173${route.path}`, { waitUntil: 'networkidle0', timeout: 10000 });
        } catch (e) {
            console.log(`Timeout or error on ${route.path}, continuing anyway...`);
        }

        // Wait a little extra for data fetching and rendering
        await new Promise(r => setTimeout(r, 2500));
        await page.screenshot({ path: path.join(screenshotDir, `${route.name}.png`), fullPage: false });
        console.log(`Saved screenshot for ${route.name}`);
    }

    await browser.close();
})();
