package com.example.walk_a_living

import com.example.walk_a_living.utils.CodeGenerator
import com.example.walk_a_living.utils.CodeVerificationResult
import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun verifyVoucherWithDStartingServiceCode_decodesAsValidVoucher() {
        val (cleanCode, _) = CodeGenerator.generateVoucherCode("DT", 1)
        val result = CodeGenerator.verifyAndDecodeCode(cleanCode, emptySet())
        assertTrue("Service code DT starting with D must decode as ValidVoucher", result is CodeVerificationResult.ValidVoucher)
        val voucherResult = result as CodeVerificationResult.ValidVoucher
        assertEquals("DT", voucherResult.serviceCode)
    }

    @Test
    fun verifyDonationCode_decodesAsValidDonation() {
        val (cleanCode, _) = CodeGenerator.generateDonationCode(50)
        val result = CodeGenerator.verifyAndDecodeCode(cleanCode, emptySet())
        assertTrue("Donation code must decode as ValidDonation", result is CodeVerificationResult.ValidDonation)
        val donationResult = result as CodeVerificationResult.ValidDonation
        assertEquals(50, donationResult.points)
    }
}