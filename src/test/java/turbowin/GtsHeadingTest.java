package turbowin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.io.File;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class GtsHeadingTest {
  @Rule public TemporaryFolder folder = new TemporaryFolder();

  @Test
  public void formatsBulletinWithObservationDayAndHour() {
    GtsHeading heading = new GtsHeading(" smvf01 ", " lim1 ");
    assertEquals(
        "SMVF01 LIM1 030400\nBBXX\nSHIP 0304/ 99340 =",
        heading.prependTo("BBXX SHIP 0304/ 99340 =", "03", "04"));
  }

  @Test
  public void preservesDisabledAndEmptyOutputs() {
    String observation = "BBXX SHIP 1714/ 99340 =";
    assertEquals(observation, GtsHeading.EMPTY.prependTo(observation, "17", "14"));
    assertEquals("", new GtsHeading("SMVF01", "LIMM").prependTo("", "17", "14"));
  }

  @Test
  public void rejectsIncompleteAndInvalidPairs() {
    assertThrows(IllegalArgumentException.class, () -> new GtsHeading("", "LIMM"));
    assertThrows(IllegalArgumentException.class, () -> new GtsHeading("SMVF01", ""));
    assertThrows(IllegalArgumentException.class, () -> new GtsHeading("SMVF1A", "LIMM"));
    assertThrows(IllegalArgumentException.class, () -> new GtsHeading("SMVF01", "LI-M"));
  }

  @Test
  public void savesAndReloadsHeadingAndDefaultsForLegacyConfiguration() throws Exception {
    GtsHeading original = main.gtsHeading;
    String[] originalLines = main.configuratie_regels.clone();
    try {
      GtsHeading heading = new GtsHeading("SMVF01", "LIMM");
      main.gtsHeading = heading;
      ConfigurationManager.fillConfigurationLines();
      File configuration = new File(folder.getRoot(), main.CONFIGURATION_FILE);
      ConfigurationFileStore.save(
          configuration, main.configuratie_regels, main.MAX_AANTAL_CONFIGURATIEREGELS);
      String[] reloaded = new String[main.MAX_AANTAL_CONFIGURATIEREGELS];
      ConfigurationFileStore.read(configuration, reloaded, reloaded.length);

      main.gtsHeading = GtsHeading.EMPTY;
      ConfigurationManager.parseConfigurationLines(
              java.util.Arrays.stream(reloaded)
                  .filter(line -> line != null && line.startsWith("gts "))
                  .toArray(String[]::new))
          .apply();
      assertEquals(heading, main.gtsHeading);

      ConfigurationManager.parseConfigurationLines(
              new String[] {main.STATION_ID_TXT + main.station_ID})
          .apply();
      assertEquals(GtsHeading.EMPTY, main.gtsHeading);
    } finally {
      main.gtsHeading = original;
      System.arraycopy(originalLines, 0, main.configuratie_regels, 0, originalLines.length);
    }
  }
}
