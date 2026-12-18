import Observation
import SwiftUI

struct ToastMessage: Identifiable, Equatable {
    let id = UUID()
    let title: String
    var message: String?
}

@MainActor
@Observable
final class ToastCenter {
    private(set) var current: ToastMessage?
    @ObservationIgnored private var dismissTask: Task<Void, Never>?

    func show(_ title: String, message: String? = nil) {
        current = ToastMessage(title: title, message: message)
        dismissTask?.cancel()
        dismissTask = Task {
            try? await Task.sleep(for: .seconds(3))
            if !Task.isCancelled { current = nil }
        }
    }

    func show(error: Error, title: String) {
        show(title, message: error.localizedDescription)
    }

    func dismiss() { current = nil }
}

struct ToastOverlay: ViewModifier {
    @Environment(ToastCenter.self) private var toasts

    func body(content: Content) -> some View {
        content.overlay(alignment: .top) {
            if let toast = toasts.current {
                VStack(alignment: .leading, spacing: 4) {
                    Text(toast.title).font(.headline)
                    if let message = toast.message {
                        Text(message).font(.subheadline).foregroundStyle(.secondary)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding()
                .background(.regularMaterial, in: .rect(cornerRadius: 16))
                .padding(.horizontal)
                .transition(.move(edge: .top).combined(with: .opacity))
                .onTapGesture { toasts.dismiss() }
                .accessibilityAddTraits(.isStaticText)
            }
        }
        .animation(.spring(duration: 0.3), value: toasts.current)
    }
}

extension View {
    func toastOverlay() -> some View { modifier(ToastOverlay()) }
}
