package dev.fbvictorhugo.quackhook.core

import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.runBlocking
import org.junit.Test

class QuackHookTest {

    @Test
    fun testSendDiscordWithDsl() {
        val webhookUrl = "https://discord.com/api/webhooks/......."
        val quackHook = QuackHook(webhookUrl)

        val response = runBlocking {
            quackHook.send {
                discord {
                    username("QuackHook")
                    content("see below for the quack")
                    embed {
                        title("Duck Duck")
                        description("QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK")
                        color(0xFFFF00)
                    }
                }
            }
        }

        assertNotNull(response)
    }


    @Test
    fun testSendJsonWithDsl() {
        val webhookUrl = "https://amigododev.com/api/hook/83d6d4e7418a47ba"
        val quackHook = QuackHook(webhookUrl)

        val response = runBlocking {
            quackHook.send {
                json {
                    put("name", "DuckDuck")
                    put("message", "QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK")
                }
            }
        }

        assertNotNull(response)
    }

}