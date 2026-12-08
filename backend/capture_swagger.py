import asyncio
import os
from playwright.async_api import async_playwright

async def capture_swagger_endpoint(page, endpoint_path, method, output_file, click_try=True):
    # Construct the ID that Swagger uses for the endpoint
    # E.g., /api/v1/auth/login -> operations-auth-controller-login
    # Actually Swagger UI uses a specific ID format. We can just search for the endpoint path and method.
    
    # Wait for the Swagger UI to load
    await page.wait_for_selector('.swagger-ui')
    
    # Expand the specific endpoint
    # Swagger uses IDs like `operations-{tag}-{operationId}` but it also has data attributes.
    # We can find the element with data-path="endpoint_path" and class matching the method.
    # E.g. <div class="opblock opblock-post" id="operations-auth-controller-login">
    # Easiest way is to find by xpath or text
    
    # Find the operation block by looking for the span containing the endpoint path, then going up to the opblock
    opblock = page.locator(f".opblock.opblock-{method.lower()}:has(span.opblock-summary-path[data-path='{endpoint_path}'])")
    
    if await opblock.count() == 0:
        print(f"Endpoint {method} {endpoint_path} not found")
        return
        
    opblock = opblock.first
    
    # Click to expand if not expanded
    is_expanded = await opblock.evaluate('el => el.classList.contains("is-open")')
    if not is_expanded:
        await opblock.locator('.opblock-summary').click()
        await asyncio.sleep(0.5)
        
    if click_try:
        try_btn = opblock.locator('.try-out__btn')
        if await try_btn.is_visible():
            await try_btn.click()
            await asyncio.sleep(0.5)
            
            # Execute
            execute_btn = opblock.locator('.execute')
            if await execute_btn.is_visible():
                await execute_btn.click()
                await asyncio.sleep(1.5) # Wait for response
    
    # Screenshot the whole opblock
    await opblock.screenshot(path=output_file)
    print(f"Saved {output_file}")


async def capture_swagger_ui_general(page, output_file):
    await page.wait_for_selector('.swagger-ui')
    # hide topbar if needed
    await page.evaluate('document.querySelector(".topbar").style.display="none";')
    # take screenshot of the top section
    element = page.locator('.information-container')
    await element.screenshot(path=output_file)


async def main():
    os.makedirs('docs/images/swagger', exist_ok=True)
    async with async_playwright() as p:
        browser = await p.chromium.launch(headless=True)
        page = await browser.new_page(viewport={'width': 1200, 'height': 1500})
        await page.goto('http://localhost:8081/swagger-ui/index.html')
        
        # General Info
        await capture_swagger_ui_general(page, 'docs/images/swagger/general_info.png')
        
        endpoints_to_capture = [
            ('/api/v1/auth/login', 'post', 'login.png', True),
            ('/api/v1/borrowers', 'get', 'borrowers_get.png', True),
            ('/api/v1/loan-applications', 'get', 'loan_applications_get.png', True),
            ('/api/v1/loans', 'get', 'loans_get.png', True),
            ('/api/v1/accounting/accounts', 'get', 'accounting_accounts.png', True),
            ('/api/v1/delinquency/reports/trends', 'get', 'delinquency_trends.png', True)
        ]
        
        for ep, method, filename, click in endpoints_to_capture:
            await capture_swagger_endpoint(page, ep, method, f'docs/images/swagger/{filename}', click)
            
        await browser.close()

if __name__ == '__main__':
    asyncio.run(main())
