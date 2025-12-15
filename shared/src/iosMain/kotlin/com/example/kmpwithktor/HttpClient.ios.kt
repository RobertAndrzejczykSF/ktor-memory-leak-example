package com.example.kmpwithktor

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.*
import platform.Foundation.NSURLSessionAuthChallengeCancelAuthenticationChallenge
import platform.Foundation.NSURLSessionAuthChallengePerformDefaultHandling

actual fun createHttpClient(certificatePinning: CertificatePinning): HttpClient {
    return HttpClient(Darwin) {
        engine {
            //Keeping a reference (in this case: certificatePinning) inside the block causes a memory leak
            handleChallenge { session, task, challenge, completionHandler ->
                if (certificatePinning.isHostKnown("whatever")) {
                    completionHandler(NSURLSessionAuthChallengePerformDefaultHandling, null)
                } else {
                    completionHandler(NSURLSessionAuthChallengeCancelAuthenticationChallenge, null)
                }
            }
        }
    }
}