import SwiftUI

struct HomeView: View {
    @Environment(AuthStore.self) private var auth
    @Environment(Router.self) private var router
    @Environment(ToastCenter.self) private var toasts
    @AppStorage("theme") private var theme: AppTheme = .system
    @State private var showSheet = false

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                Image("Logo")
                    .resizable()
                    .frame(width: 128, height: 128)
                    .accessibilityLabel("T4 logo")

                Text("👋 Hello, T4 App")
                    .font(.largeTitle.bold())
                    .multilineTextAlignment(.center)

                Divider()

                Text("Native SwiftUI, sharing one type-safe API with web.")
                    .font(.subheadline)
                    .multilineTextAlignment(.center)
                Text("The T4 Stack is made by [Tim Miller](https://twitter.com/ogtimothymiller), give it a star [on GitHub](https://github.com/timothymiller/t4-app).")
                    .font(.subheadline)
                    .multilineTextAlignment(.center)

                HStack(spacing: 16) {
                    Link("Learn More…", destination: URL(string: "https://t4stack.com/")!)
                        .buttonStyle(.bordered)
                    Picker("Theme", selection: $theme) {
                        ForEach(AppTheme.allCases) { Text($0.label).tag($0) }
                    }
                    .pickerStyle(.menu)
                }

                Text("🦮🐴 App Demos").font(.title3.bold()).padding(.top, 8)

                VStack(spacing: 10) {
                    demoButton("Virtualized List") { router.push(.virtualizedList) }
                    demoButton("Fetching Data") { router.push(.dataFetching) }
                    demoButton("Params") { router.push(.params(id: "tim")) }
                    demoButton("Show Toast") { toasts.show("Hello world!", message: "Description here") }
                    demoButton("Bottom Sheet") { showSheet = true }
                }
                .frame(maxWidth: 320)

                if auth.isSignedIn {
                    Button("Sign Out") { Task { await auth.signOut() } }
                        .buttonStyle(.borderedProminent)
                } else {
                    HStack {
                        Button("Sign In") { router.push(.signIn) }
                        Button("Sign Up") { router.push(.signUp) }
                    }
                    .buttonStyle(.borderedProminent)
                }
            }
            .padding()
            .frame(maxWidth: .infinity)
        }
        .navigationTitle("Home")
        .toolbarVisibility(.hidden, for: .navigationBar)
        .sheet(isPresented: $showSheet) {
            Button { showSheet = false } label: {
                Image(systemName: "chevron.down")
                    .font(.title)
                    .frame(width: 64, height: 64)
            }
            .buttonStyle(.bordered)
            .buttonBorderShape(.circle)
            .accessibilityLabel("Close sheet")
            .presentationDetents([.fraction(0.8)])
            .presentationDragIndicator(.visible)
        }
    }

    private func demoButton(_ title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title).frame(maxWidth: .infinity)
        }
        .buttonStyle(.bordered)
        .controlSize(.large)
    }
}
