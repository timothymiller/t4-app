import SwiftUI

struct PasswordResetView: View {
    enum Mode { case requestEmail, newPassword }

    let mode: Mode
    @Environment(AuthStore.self) private var auth
    @Environment(Router.self) private var router
    @Environment(ToastCenter.self) private var toasts
    @State private var value = ""
    @State private var isWorking = false

    private var isEmail: Bool { mode == .requestEmail }

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text(isEmail ? "Reset your password" : "Choose a new password").font(.title3.bold())
            Text(isEmail
                 ? "We’ll email you a link to set a new password."
                 : "Enter the new password for your account.")
                .foregroundStyle(.secondary)

            Group {
                if isEmail {
                    TextField("Email", text: $value)
                        .textContentType(.emailAddress)
                        .keyboardType(.emailAddress)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                } else {
                    SecureField("New password", text: $value).textContentType(.newPassword)
                }
            }
            .textFieldStyle(.roundedBorder)

            Button {
                submit()
            } label: {
                Group {
                    if isWorking { ProgressView() } else { Text(isEmail ? "Send reset link" : "Update password") }
                }
                .frame(maxWidth: .infinity)
            }
            .buttonStyle(.borderedProminent)
            .controlSize(.large)
            .disabled(value.isEmpty || isWorking)
            Spacer()
        }
        .padding(24)
        .frame(maxWidth: 420)
        .navigationTitle("Password Reset")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func submit() {
        isWorking = true
        Task {
            defer { isWorking = false }
            do {
                if isEmail {
                    try await auth.sendPasswordReset(email: value)
                    toasts.show("Check your email", message: "A password reset link is on its way.")
                } else {
                    try await auth.updatePassword(value)
                    toasts.show("Password updated")
                }
                router.popToRoot()
            } catch {
                toasts.show(error: error, title: isEmail ? "Password reset request failed" : "Password change failed")
            }
        }
    }
}
