## The project demonstrates memory leak on iOS, related with ktor/challenge handling

If a reference is passed to the `handleChallenge`, it is "never" released, even if an `HttpClient` instance is closed.

```kotlin
actual fun createHttpClient(certificatePinning: CertificatePinning): HttpClient {
    return HttpClient(Darwin) {
        engine {
            //Keeping a reference (in this case: certificatePinning) inside the block causes a memory leak
            handleChallenge { session, task, challenge, completionHandler ->
                certificatePinning //do something with it
            }
        }
    }
}
```

```kotlin
final class CountriesViewModel: ObservableObject {
    
    deinit {
        NSLog("--- Deinitialising contentViewModel") //Never called, even if a coresponding view is removed from the view hierarchy
    }
}

extension CountriesViewModel: CertificatePinning {
    func isHostKnown(host: String) -> Bool {
        false
    }
}
```

A log output with the memory leak.
```console
--- Will create httpClient
--- Did create httpClient
--- Will close httpClient
--- Did close httpClient
--- Will create httpClient
--- Did create httpClient
--- Will close httpClient
--- Did close httpClient
--- Will create httpClient
--- Did create httpClient
--- Will close httpClient
--- Did close httpClient
```

If the `handleChallenge` does not capture the certificate pinning reference, the `deinit` is called. A log output without the memory leak.

```kotlin
actual fun createHttpClient(certificatePinning: CertificatePinning): HttpClient {
    return HttpClient(Darwin) {
        engine {
            handleChallenge { session, task, challenge, completionHandler ->
                //empty body
            }
        }
    }
}
```

```console
--- Will create httpClient
--- Did create httpClient
--- Will close httpClient
--- Did close httpClient
--- Will create httpClient
--- Did create httpClient
2025-12-15 12:09:05.346520+0100 iosApp[25691:339899] --- Deinitialising contentViewModel
--- Will close httpClient
--- Did close httpClient
2025-12-15 12:09:12.518936+0100 iosApp[25691:339899] --- Deinitialising contentViewModel
--- Will create httpClient
--- Did create httpClient
--- Will close httpClient
--- Did close httpClient
2025-12-15 12:09:26.840629+0100 iosApp[25691:339899] --- Deinitialising contentViewModel
--- Will create httpClient
--- Did create httpClient
--- Will close httpClient
--- Did close httpClient
2025-12-15 12:09:34.132801+0100 iosApp[25691:339899] --- Deinitialising contentViewModel
```