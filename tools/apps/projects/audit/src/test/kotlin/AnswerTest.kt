class AnswerTest {
    @org.junit.Test fun answerIs42() {
        org.junit.Assert.assertEquals(42, Answer().of(41))
        // The name of an internal member ends with that of its module.
        org.junit.Assert.assertEquals(listOf("of\$named"), Answer::class.java.declaredMethods.map { it.name })
    }
}
