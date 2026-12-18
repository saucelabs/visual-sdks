package com.saucelabs.visual.integration;

import au.com.origin.snapshots.Expect;
import au.com.origin.snapshots.junit5.SnapshotExtension;
import com.saucelabs.visual.CheckOptions;
import com.saucelabs.visual.junit5.TestMetaInfoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith({TestMetaInfoExtension.class, SnapshotExtension.class})
public class VariantIT extends IntegrationBase {
  Expect expect;

  private void loginAs(String username) {
    LoginPage loginPage = new LoginPage();
    loginPage.open();
    driver.manage().deleteAllCookies();
    loginPage.open();
    loginPage.getInputUsername().sendKeys(username);
    loginPage.getInputPassword().sendKeys("secret_sauce");
    loginPage.getBtnSubmit().click();
  }

  @Test
  public void checkWithoutVariant() {
    loginAs("standard_user");
    String id = sauceVisualCheck("Variant test");
    expect.toMatchSnapshot(getSnapshotResult(id));
  }

  @Test
  public void checkWithVariantA() {
    loginAs("problem_user");
    String id =
        sauceVisualCheck(
            "Variant test", new CheckOptions.Builder().withVariant("variant-a").build());
    expect.toMatchSnapshot(getSnapshotResult(id));
  }
}
