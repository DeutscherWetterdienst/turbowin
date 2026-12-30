package turbowin;

import java.util.Locale;

/** Optional abbreviated heading for an exported FM 13 bulletin. */
record GtsHeading(String ttaaii, String cccc) {
  static final GtsHeading EMPTY = new GtsHeading("", "");

  GtsHeading {
    ttaaii = ttaaii.trim().toUpperCase(Locale.ROOT);
    cccc = cccc.trim().toUpperCase(Locale.ROOT);
    if (!(ttaaii.isEmpty() && cccc.isEmpty())
        && !(ttaaii.matches("[A-Z]{4}[0-9]{2}") && cccc.matches("[A-Z0-9]{4}"))) {
      throw new IllegalArgumentException(
          "Enter both GTS heading fields or leave both blank. "
              + "TTAAii requires four letters and two digits. CCCC requires four letters or digits.");
    }
  }

  String prependTo(String observation, String day, String hour) {
    if (ttaaii.isEmpty() || !observation.startsWith("BBXX ")) {
      return observation;
    }
    return ttaaii + " " + cccc + " " + day + hour + "00\nBBXX\n" + observation.substring(5);
  }
}
