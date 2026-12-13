package id.royan.latihantugasakhir;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CurrencyFormatterTest {
    @Test
    public void formatsWholeRupiahWithoutFractionalDigits() {
        assertEquals("IDR 12.345", CurrencyFormatter.formatRupiah(12345));
    }
}
