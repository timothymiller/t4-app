import SwiftUI

struct ParamsView: View {
    let id: String
    @Environment(Router.self) private var router

    var body: some View {
        VStack(spacing: 16) {
            Text("This value is passed via params")
                .font(.title2.bold())
                .multilineTextAlignment(.center)
            Text("User ID: \(id)").fontWeight(.bold)
            Button("Go Home", systemImage: "chevron.left") { router.popToRoot() }
                .buttonStyle(.bordered)
        }
        .padding()
        .navigationTitle("Params")
    }
}
