package com.carlosjimz87.wandertrack.ui.composables.auth

import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals

class SignUpPasswordRequirementsTest {

    @Test
    fun `empty password meets no requirement`() {
        assertEquals(
            SignUpPasswordRequirements(hasMinLength = false, hasNumber = false),
            signUpPasswordRequirements("")
        )
    }

    @Test
    fun `seven characters do not meet the length requirement`() {
        assertEquals(false, signUpPasswordRequirements("abcdefg").hasMinLength)
    }

    @Test
    fun `eight letters meet the length requirement but not the number one`() {
        assertEquals(
            SignUpPasswordRequirements(hasMinLength = true, hasNumber = false),
            signUpPasswordRequirements("password")
        )
    }

    @Test
    fun `a digit anywhere meets the number requirement`() {
        assertEquals(
            SignUpPasswordRequirements(hasMinLength = false, hasNumber = true),
            signUpPasswordRequirements("pass1")
        )
    }

    @Test
    fun `eight characters with a digit meet both requirements`() {
        assertEquals(
            SignUpPasswordRequirements(hasMinLength = true, hasNumber = true),
            signUpPasswordRequirements("passw0rd")
        )
    }

    @Test
    fun `surrounding whitespace does not count towards the length`() {
        assertEquals(false, signUpPasswordRequirements("  abcdefg  ").hasMinLength)
    }

    @Test
    fun `indicator updates as the password is typed`() {
        val typed = "passwor1".runningFold("") { acc, c -> acc + c }.drop(1)
        val states = typed.map(::signUpPasswordRequirements)

        assertEquals(false, states[6].hasMinLength)
        assertEquals(false, states[6].hasNumber)
        assertEquals(SignUpPasswordRequirements(hasMinLength = true, hasNumber = true), states[7])
    }
}
