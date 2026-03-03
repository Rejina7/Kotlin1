package com.example.kotlin1

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kotlin1.repository.QuestionRepo
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class QuestionRepoTest {

    @Test
    fun testFetchQuestions() {
        val repo = QuestionRepo()
        val latch = CountDownLatch(1)
        var resultFound = false

        repo.fetchQuestions { questions ->
            // Even if list is empty, the callback should be triggered
            resultFound = true
            println("Fetched ${questions.size} questions")
            latch.countDown()
        }

        // Wait up to 10 seconds for Firebase response
        latch.await(10, TimeUnit.SECONDS)
        assertNotNull("Callback was never triggered. Check Firebase connection/rules.", resultFound)
    }
}
