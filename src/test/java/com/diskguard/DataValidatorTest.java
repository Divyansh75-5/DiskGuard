// check Invalid CSV data
package com.diskguard;
import com.diskguard.reader.CsvReader;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
class DataValidatorTest {

    @Test
    void rejectsOutOfRangeInodeAndNegative() throws Exception {
        Path tmp = Files.createTempFile("bad", ".csv");
        Files.writeString(tmp, "date,host,used_gb,total_gb,inode_pct\n2026-09-01,h1,10,100,101\n");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new CsvReader().read(tmp.toString()));
        assertTrue(ex.getMessage().contains("inode_pct"));
    }

    @Test
    void rejectsDuplicateHostDate() throws Exception {
        Path tmp = Files.createTempFile("dup", ".csv");
        Files.writeString(tmp, "date,host,used_gb,total_gb,inode_pct\n2026-09-01,h1,10,100,50\n2026-09-01,h1,20,100,50\n");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new CsvReader().read(tmp.toString()));
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate"));
    }

    @Test
    void rejectsUsedGreaterThanTotal() throws Exception {
        Path tmp = Files.createTempFile("gt", ".csv");
        Files.writeString(tmp, "date,host,used_gb,total_gb,inode_pct\n2026-09-01,h1,200,100,50\n");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new CsvReader().read(tmp.toString()));
        assertTrue(ex.getMessage().contains("used_gb"));
    }

    @Test
    void rejectsInvalidDate() throws Exception {
        Path tmp = Files.createTempFile("date", ".csv");
        Files.writeString(tmp, "date,host,used_gb,total_gb,inode_pct\n2026-09-99,h1,10,100,50\n");
        assertThrows(IllegalArgumentException.class, () -> new CsvReader().read(tmp.toString()));
    }

    @Test
    void rejectsMissingColumn() throws Exception {
        Path tmp = Files.createTempFile("col", ".csv");
        Files.writeString(tmp, "date,host,used_gb,total_gb\n2026-09-01,h1,10,100\n");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new CsvReader().read(tmp.toString()));
        assertTrue(ex.getMessage().contains("inode_pct"));
    }

    @Test
    void acceptsUnsortedRowsAndSorts() throws Exception {
        Path tmp = Files.createTempFile("sort", ".csv");
        Files.writeString(tmp, "date,host,used_gb,total_gb,inode_pct\n2026-09-03,h1,30,100,1\n2026-09-01,h1,10,100,1\n2026-09-02,h1,20,100,1\n");
        var list = new CsvReader().read(tmp.toString());
        assertEquals(3, list.size());
        assertEquals(LocalDateShim.parse("2026-09-01"), list.get(0).getDate());
        assertEquals(LocalDateShim.parse("2026-09-03"), list.get(2).getDate());
    }

    // tiny shim to avoid extra import noise in the string block
    static class LocalDateShim {
        static java.time.LocalDate parse(String s) { return java.time.LocalDate.parse(s); }
    }
}
