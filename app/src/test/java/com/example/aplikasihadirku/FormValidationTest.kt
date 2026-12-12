package com.example.aplikasihadirku

import com.example.aplikasihadirku.view.FormValidation
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FormValidationTest {

    @Test
    fun validateAcademicEmail_acceptsAcIdDomain_rejectsOthers() {
        assertNull(FormValidation.validateAcademicEmail("dimas@ft.umy.ac.id"))
        assertNull(FormValidation.validateAcademicEmail("DOSEN@UMY.AC.ID"))
        assertNotNull(FormValidation.validateAcademicEmail(""))
        assertNotNull(FormValidation.validateAcademicEmail("user@gmail.com"))
        assertNotNull(FormValidation.validateAcademicEmail("user@umy.ac.id.com"))
        assertNotNull(FormValidation.validateAcademicEmail("user"))
    }

    @Test
    fun validateSks_requiresRange1To6() {
        assertNull(FormValidation.validateSks("1"))
        assertNull(FormValidation.validateSks("3"))
        assertNull(FormValidation.validateSks("6"))
        assertNotNull(FormValidation.validateSks(""))
        assertNotNull(FormValidation.validateSks("0"))
        assertNotNull(FormValidation.validateSks("7"))
        assertNotNull(FormValidation.validateSks("abc"))
    }

    @Test
    fun validatePertemuan_requiresAtLeast1() {
        assertNull(FormValidation.validatePertemuan("1"))
        assertNull(FormValidation.validatePertemuan("16"))
        assertNotNull(FormValidation.validatePertemuan(""))
        assertNotNull(FormValidation.validatePertemuan("0"))
    }

    @Test
    fun validateDateAndTime_checksStrictFormatAndOrder() {
        assertNull(FormValidation.validateDateYyyyMmDd("2026-12-12"))
        assertNotNull(FormValidation.validateDateYyyyMmDd("2026-02-30"))
        assertNotNull(FormValidation.validateDateYyyyMmDd("12-12-2026"))

        assertNull(FormValidation.validateTimeHhMmSs("08:00:00", "Jam buka"))
        assertNotNull(FormValidation.validateTimeHhMmSs("25:00:00", "Jam buka"))
        assertNotNull(FormValidation.validateTimeHhMmSs("08:00", "Jam buka"))

        assertNull(FormValidation.validateTimeRange("08:00:00", "10:00:00"))
        assertNotNull(FormValidation.validateTimeRange("10:00:00", "10:00:00"))
        assertNotNull(FormValidation.validateTimeRange("11:00:00", "10:00:00"))
    }

    @Test
    fun validateDateTimeRange_requiresDeadlineAfterOpenTime() {
        assertNull(FormValidation.validateDateTimeYyyyMmDdHhMmSs("2026-12-12 08:00:00", "Waktu buka"))
        assertNotNull(FormValidation.validateDateTimeYyyyMmDdHhMmSs("2026-12-12 08:00", "Waktu buka"))

        assertNull(
            FormValidation.validateDateTimeRange(
                "2026-12-12 08:00:00",
                "2026-12-13 23:59:00"
            )
        )
        assertNotNull(
            FormValidation.validateDateTimeRange(
                "2026-12-12 08:00:00",
                "2026-12-12 08:00:00"
            )
        )
        assertNotNull(
            FormValidation.validateDateTimeRange(
                "2026-12-12 10:00:00",
                "2026-12-12 09:00:00"
            )
        )
    }

    @Test
    fun validateSubmissionLink_requiresHttpOrHttps() {
        assertNull(FormValidation.validateSubmissionLink("https://drive.google.com/file/d/123"))
        assertNull(FormValidation.validateSubmissionLink("http://github.com/user/repo"))
        assertNotNull(FormValidation.validateSubmissionLink(""))
        assertNotNull(FormValidation.validateSubmissionLink("drive.google.com/file"))
        assertNotNull(FormValidation.validateSubmissionLink("ftp://files.kampus.ac.id/tugas.zip"))
        assertNotNull(FormValidation.validateSubmissionLink("https://"))
        assertNotNull(FormValidation.validateSubmissionLink("https://example.com/my file"))
    }

    @Test
    fun validatePersonName_allowsAcademicTitles_rejectsNumbersAndWeirdSymbols() {
        assertNull(FormValidation.validatePersonName("Dimas Prastyo Aditama"))
        assertNull(FormValidation.validatePersonName("Haris Setyawan, S.T., M.Eng."))
        assertNull(FormValidation.validatePersonName("Dr. Al-Ghazali Ma'ruf, S.Kom."))
        assertNotNull(FormValidation.validatePersonName(""))
        assertNotNull(FormValidation.validatePersonName("   "))
        assertNotNull(FormValidation.validatePersonName("Dimas 123"))
        assertNotNull(FormValidation.validatePersonName("Dimas@Aditama"))
        assertNotNull(FormValidation.validatePersonName("Dimas_Aditama!"))
    }

    @Test
    fun validateNimNidn_requiresDigitsOnly() {
        assertNull(FormValidation.validateNimNidn("20240140121", "NIM"))
        assertNull(FormValidation.validateNimNidn("0512038901", "NIDN"))
        assertNotNull(FormValidation.validateNimNidn("", "NIM"))
        assertNotNull(FormValidation.validateNimNidn("   ", "NIM"))
        assertNotNull(FormValidation.validateNimNidn("2024ABC121", "NIM"))
        assertNotNull(FormValidation.validateNimNidn("2024-014-0121", "NIM"))
        assertNotNull(FormValidation.validateNimNidn("2024 0140", "NIM"))
    }
}
