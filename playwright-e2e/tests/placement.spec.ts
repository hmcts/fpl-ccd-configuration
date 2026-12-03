import { test } from '../fixtures/create-fixture';
import { createCase, updateCase } from "../utils/api-helper";
import caseData from '../caseData/caseInPrepareForHearing.json' assert { type: "json" };
import { CTSCUser, newSwanseaLocalAuthorityUserOne, HighCourtAdminUser } from "../settings/user-credentials";
import { expect } from "@playwright/test";
import { testConfig } from "../settings/test-config";
import { setHighCourt } from '../utils/update-case-details';

test.describe('Placement', () => {
  const dateTime = new Date().toISOString();
  let caseNumber: string;
  let caseName: string;
  test.beforeEach(async () => {
    caseNumber = await createCase('e2e case', newSwanseaLocalAuthorityUserOne);
    expect(caseNumber).toBeDefined();
  });

  test('Check Placement Application High Court WA Task @xbrowser',
    async ({ page, signInPage, placement,
      caseFileView }) => {
      caseName = 'Placement Application High Court WA Task ' + dateTime.slice(0, 10);
      setHighCourt(caseData);
      expect(await updateCase(caseName, caseNumber, caseData)).toBeTruthy();
      await signInPage.visit();
      await signInPage.login(CTSCUser.email, CTSCUser.password)
      await signInPage.navigateToCaseDetails(caseNumber);

      await placement.gotoNextStep('Placement');
      await placement.submitPlacementOrder();

      //Check CFV
      await caseFileView.goToCFVTab();
      await caseFileView.clickFolder('Placement applications and responses');
      await expect(page.getByRole('tree')).toContainText('testPdf.pdf');
      await expect(page.getByRole('tree')).toContainText('testPdf2.pdf');
      await expect(page.getByRole('tree')).toContainText('testPdf3.pdf');
      await caseFileView.clickFolder('Confidential');
      await expect(page.getByRole('tree')).toContainText('testPdf4.pdf');
      await placement.clickSignOut();

      if (testConfig.waEnabled) {
          test.step.skip('Check Placement Application High Court WA Task', async () => {
           //Skipped until high court test user is fixed
              //Test WA Task exists
              await signInPage.visit();
              await signInPage.login(HighCourtAdminUser.email, HighCourtAdminUser.password);
              await signInPage.navigateToCaseDetails(caseNumber);
              await placement.tabNavigation('Tasks');
              await placement.waitForTask('Check Placement Application (High Court)');

              // Assign and complete the task
              await page.locator('exui-case-task').filter({hasText: 'Check Placement Application ('}).locator('#action_claim').click();
              await page.getByText('Mark as done').click();
              await page.getByRole('button', {name: "Mark as done"}).click();

              // Should be no more tasks on the page
              await expect(page.getByText('Check Placement Application (High Court)')).toHaveCount(0);
          });
      }
    });

  test('CTSC actions notice of placement @xbrowser',
    async ({ page, signInPage, placement,
      caseFileView }) => {
      caseName = 'CTSC actions notice of placement' + dateTime.slice(0, 10);
      setHighCourt(caseData);
      expect(await updateCase(caseName, caseNumber, caseData)).toBeTruthy();
      await signInPage.visit();
      await signInPage.login(CTSCUser.email, CTSCUser.password)
      await signInPage.navigateToCaseDetails(caseNumber);

      await placement.gotoNextStep('Placement');
      await placement.noticeOfPlacement();

      await placement.tabNavigation('Placement');
      await expect(page.getByText(' Notice of hearing for placement ')).toBeVisible();
    })
});
