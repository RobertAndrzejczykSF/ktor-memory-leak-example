import SwiftUI
import shared

final class CountriesViewModel: ObservableObject {
    
    deinit {
        //Note!!! This is not called. Memory leak ?
        NSLog("--- Deinitialising contentViewModel") //Never called if an instance is passed to HttpClient(Darwin).engine.handleChallenge { here }
    }

    private lazy var clientAPI: ClientAPI = {
        ClientAPI(certificatePinning: self) //Pass self as a cert pinning reference.
    }()

    @Published var countries: [Country] = []

    func onViewAppear() {
        loadCountries()
    }

    func onViewDisappear() {
        clientAPI.close()
    }

    private func loadCountries() {
        Task {
            await doLoadCountries()
        }
    }
    
    @MainActor
    private func doLoadCountries() async {
        do {
            countries = try await clientAPI.getCountries()
        } catch {
            countries = []
        }
    }
}

extension CountriesViewModel: CertificatePinning {
    func isHostKnown(host: String) -> Bool {
        false
    }
}

struct CountriesView: View {
    
    @StateObject private var viewModel = CountriesViewModel()

	var body: some View {
	    VStack {
            List(viewModel.countries, id: \.name) { country in
                Text(country.name)
            }.onAppear {
                viewModel.onViewAppear()
            }.onDisappear {
                viewModel.onViewDisappear()
            }
	    }
	}
}

struct ContentView: View {

    @State var showCountries: Bool = true

	var body: some View {
	    VStack {
	        Button(showCountries ? "Hide countries" : "Show countries") {
	            showCountries.toggle()
	        }
            if showCountries {
                CountriesView()
            } else {
                Spacer()
            }
	    }
	}
}

struct ContentView_Previews: PreviewProvider {
	static var previews: some View {
		ContentView()
	}
}
