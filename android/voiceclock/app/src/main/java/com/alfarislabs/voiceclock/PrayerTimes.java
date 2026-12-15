package com.alfarislabs.voiceclock;

/** Offline prayer-time maths (standard solar-position method). No Android classes, so it can be tested anywhere. */
final class PrayerTimes {
    // method: 0 Karachi, 1 Muslim World League, 2 Egyptian, 3 Umm al-Qura
    // {fajr angle, isha angle, isha minutes after maghrib (used when angle is 0)}
    static final double[][] M = {{18, 18, 0}, {18, 17, 0}, {19.5, 17.5, 0}, {18.5, 0, 90}};
    static final int FAJR = 0, SUNRISE = 1, DHUHR = 2, ASR = 3, MAGHRIB = 4, ISHA = 5;

    private static double dsin(double d) { return Math.sin(Math.toRadians(d)); }
    private static double dcos(double d) { return Math.cos(Math.toRadians(d)); }
    private static double dtan(double d) { return Math.tan(Math.toRadians(d)); }
    private static double fix(double a, double b) { a -= b * Math.floor(a / b); return a < 0 ? a + b : a; }

    private final double lat, lng, jd;

    private PrayerTimes(double lat, double lng, double jd) { this.lat = lat; this.lng = lng; this.jd = jd; }

    /** {eqt hours, declination degrees} */
    private double[] sun(double j) {
        double d = j - 2451545.0;
        double g = fix(357.529 + 0.98560028 * d, 360);
        double q = fix(280.459 + 0.98564736 * d, 360);
        double l = fix(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g), 360);
        double e = 23.439 - 0.00000036 * d;
        double ra = Math.toDegrees(Math.atan2(dcos(e) * dsin(l), dcos(l))) / 15;
        ra = fix(ra, 24);
        double eqt = q / 15 - ra;
        double decl = Math.toDegrees(Math.asin(dsin(e) * dsin(l)));
        return new double[]{eqt, decl};
    }

    private double mid(double t) { return fix(12 - sun(jd + t)[0], 24); }

    private double angle(double ang, double t, boolean ccw) {
        double decl = sun(jd + t)[1];
        double noon = mid(t);
        double x = Math.toDegrees(Math.acos((-dsin(ang) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat)))) / 15;
        return noon + (ccw ? -x : x);
    }

    private double asr(double factor, double t) {
        double decl = sun(jd + t)[1];
        double ang = -Math.toDegrees(Math.atan(1.0 / (factor + dtan(Math.abs(lat - decl)))));
        return angle(ang, t, false);
    }

    /**
     * Minutes after local midnight for FAJR, SUNRISE, DHUHR, ASR, MAGHRIB(sunset), ISHA.
     * tz = hours from UTC on that date.
     */
    static double[] calc(int y, int mo, int d, double lat, double lng, double tz, int method, boolean hanafi) {
        if (mo <= 2) { y -= 1; mo += 12; }
        int a = y / 100, b = 2 - a + a / 4;
        double jd = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (mo + 1)) + d + b - 1524.5;
        PrayerTimes p = new PrayerTimes(lat, lng, jd - lng / (15 * 24));
        double[] m = M[Math.max(0, Math.min(M.length - 1, method))];
        double[] t = new double[6];
        t[FAJR] = p.angle(m[0], 5 / 24.0, true);
        t[SUNRISE] = p.angle(0.833, 6 / 24.0, true);
        t[DHUHR] = p.mid(12 / 24.0);
        t[ASR] = p.asr(hanafi ? 2 : 1, 13 / 24.0);
        t[MAGHRIB] = p.angle(0.833, 18 / 24.0, false);
        double adj = tz - lng / 15;
        for (int i = 0; i < 5; i++) t[i] += adj;
        t[ISHA] = m[1] > 0 ? p.angle(m[1], 18 / 24.0, false) + adj : t[MAGHRIB] + m[2] / 60.0;
        double[] out = new double[6];
        for (int i = 0; i < 6; i++) out[i] = Math.round(fix(t[i], 24) * 60 * 1.0);
        return out;
    }
}
