import SwiftUI

/// SwiftUI `List` is already virtualized (cells are reused), matching the FlashList demo.
struct CarsListView: View {
    @Environment(\.api) private var api
    @State private var state: LoadState<[Car]> = .loading

    var body: some View {
        content
            .navigationTitle("Cars")
            .task { await load() }
    }

    @ViewBuilder
    private var content: some View {
        switch state {
        case .loading:
            ProgressView("Loading…")
        case let .failed(message):
            ContentUnavailableView {
                Label("Couldn’t load cars", systemImage: "exclamationmark.triangle")
            } description: {
                Text(message)
            } actions: {
                Button("Try Again") { Task { await load() } }
            }
        case let .loaded(cars) where cars.isEmpty:
            ContentUnavailableView("No cars found.", systemImage: "car")
        case let .loaded(cars):
            List(cars) { CarRow(car: $0) }
                .refreshable { await load() }
        }
    }

    private func load() async {
        state = await .run { try await api.cars() }
    }
}

struct CarRow: View {
    let car: Car

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            HStack {
                Text("\(car.make) \(car.model)").font(.headline)
                Spacer()
                Text(car.price, format: .currency(code: "USD").precision(.fractionLength(0)))
                    .font(.headline)
            }
            Text("\(String(car.year)) · \(car.color) · \(car.mileage.formatted()) mi · \(car.fuelType) · \(car.transmission)")
                .font(.subheadline)
                .foregroundStyle(.secondary)
        }
        .padding(.vertical, 4)
        .accessibilityElement(children: .combine)
    }
}
