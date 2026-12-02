import { test } from '../fixtures/create-fixture';
import { createCase, updateCase } from "../utils/api-helper";
import caseData from '../caseData/caseSentToGatekeeper.json' assert { type: "json" };
import caseWithEpo from '../caseData/caseWithEPO.json' assert { type: "json" };
import {
    newSwanseaLocalAuthorityUserOne,
    HighCourtAdminUser,
    judgeLondonUser,
    CTSCUser
} from "../settings/user-credentials";
import { expect } from "@playwright/test";
import { testConfig } from "../settings/test-config";
import { setHighCourt } from '../utils/update-case-details';
import {urlConfig} from "../settings/urls";

test.describe('Gatekeeping Listing', () => {
  const dateTime = new Date().toISOString();
  let caseNumber: string;
  let caseName: string;
  test.beforeEach(async () => {
    caseNumber = await createCase('e2e case', newSwanseaLocalAuthorityUserOne);
    expect(caseNumber).toBeDefined();
  });

  test('Review Standard Direction Order High Court WA Task @xbrowser',
    async ({ page, signInPage, gateKeepingListing,
      caseFileView }) => {
      caseName = 'Review Standard Direction Order High Court WA Task ' + dateTime.slice(0, 10);
      setHighCourt(caseData);
      expect(await updateCase(caseName, caseNumber, caseData)).toBeTruthy();
      await signInPage.visit();
      await signInPage.login(judgeLondonUser.email, judgeLondonUser.password)
      await signInPage.navigateToCaseDetails(caseNumber);

      await gateKeepingListing.gotoNextStep('Judicial Gatekeeping');
      await gateKeepingListing.completeJudicialGatekeepingWithUploadedOrder();
      await gateKeepingListing.gotoNextStep('List Gatekeeping Hearing');
      await gateKeepingListing.addHighCourtJudgeAndCompleteGatekeepingListing();

       //assert
        await gateKeepingListing.tabNavigation('People in the case');
        await expect.soft(gateKeepingListing.page.getByText('Fee paid judge')).toBeVisible();
        await expect.soft(gateKeepingListing.page.getByText('Recorder')).toBeVisible();
        await expect.soft(gateKeepingListing.page.getByText('Fry JP',{ exact: true })).toBeVisible();
        await gateKeepingListing.tabNavigation('Hearings');
        await expect.soft(gateKeepingListing.page.getByText('Recorder Fry JP',{exact:true})).toHaveCount(2);
        //Check CFV
      await caseFileView.goToCFVTab();
      await caseFileView.clickFolder('Orders');
      await expect(page.getByRole('tree')).toContainText('testWordDoc.pdf');
      await gateKeepingListing.clickSignOut();

      if (testConfig.waEnabled) {
          //skipped until high court test user is fixed
          test.step('Check High Court Review Standard Direction Order WA Task', async () => {
              //Test WA Task exists
              await signInPage.visit();
              await signInPage.login(HighCourtAdminUser.email, HighCourtAdminUser.password);
              await signInPage.navigateToCaseDetails(caseNumber);
              await gateKeepingListing.tabNavigation('Tasks');
              await gateKeepingListing.waitForTask('Review Standard Direction Order (High Court)');

              // Assign and complete the task
              await page.getByText('Assign to me').click();
              await page.getByText('Mark as done').click();
              await page.getByRole('button', {name: "Mark as done"}).click();

              // Should be no more tasks on the page
              await expect(page.getByText('Review Standard Direction Order (High Court)')).toHaveCount(0);
          });
      }
    });
    test('List Urgent Direction Order - CTS User @xbrowser',
        async ({page, signInPage, gateKeepingListing}) => {

            caseName = 'List urgent direction order by CTSC user ' + dateTime.slice(0, 10);
            expect(await updateCase(caseName, caseNumber, caseWithEpo)).toBeTruthy();
            await signInPage.visit();
            await signInPage.login(CTSCUser.email, CTSCUser.password)
            await signInPage.navigateToCaseDetails(caseNumber);
            await gateKeepingListing.gotoNextStep('Add urgent directions');
            await gateKeepingListing.completeUrgentDirectionsOrder();
            await expect.soft(page.getByText('has been updated with event: Add urgent directions')).toBeVisible();
            await gateKeepingListing.tabNavigation('Draft orders');
            await expect(page.getByRole('cell', {name: 'draft-urgent-directions-order'})).toBeVisible();
            await gateKeepingListing.gotoNextStep('List Gatekeeping Hearing');
            await gateKeepingListing.completeUDOListing();
            await expect.soft(page.getByText('has been updated with event: List Gatekeeping Hearing')).toBeVisible();
            await gateKeepingListing.tabNavigation('Orders');
            await expect(page.getByRole('cell', {name: 'urgent-directions-order.pdf'}).locator('div').nth(1)).toBeVisible();
            await expect(page.locator('ccd-read-multi-select-list-field').filter({hasText: 'Emergency protection order'}).locator('span')).toBeVisible();
            await expect(page.locator('ccd-field-read-label').filter({hasText: /^Prevent removal from an address$/}).locator('div')).toBeVisible();

        });

    test('Admin send High Court Case to Gatekeeping', async ({ page, signInPage, gateKeepingListing, historyPage}) => {
        await test.step('Login and create case', async() => {
            caseName = 'Review Standard Direction Order High Court WA Task for gatekeeping' + dateTime.slice(0, 10);
            expect(await updateCase(caseName, caseNumber, caseWithEpo)).toBeTruthy();
            await signInPage.visit();
            await signInPage.login(CTSCUser.email, CTSCUser.password);
            await signInPage.navigateToCaseDetails(caseNumber);
        });

        await test.step('validate Family man reference number and case status', async() => {
            await gateKeepingListing.tabNavigation('History');
            await expect(historyPage.endStateCell).toBeVisible();
            await expect(historyPage.gatekeepingCell).toBeVisible();
        });
    });

  });
