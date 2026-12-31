import SwiftUI
import CalendarUI

@main
struct WorkCalendar: App {
    var body: some Scene {
        WindowGroup { CalendarHost().ignoresSafeArea() }
    }
}

struct CalendarHost: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        CalendarKt.mainController {
            Task { @MainActor in await checkStore() }
        }
    }
    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}

private struct Lookup: Decodable {
    struct Entry: Decodable {
        let version: String
        let trackId: Int
        let bundleId: String
    }
    let results: [Entry]
}

@MainActor private func checkStore() async {
    guard let id = Bundle.main.bundleIdentifier else { return }
    let language = Locale.preferredLanguages.first?.prefix(2)
    func local(_ en: String, _ ru: String, _ lv: String) -> String {
        language == "ru" ? ru : language == "lv" ? lv : en
    }
    let country = Locale.current.regionCode ?? "LV"
    guard let url = URL(string: "https://itunes.apple.com/lookup?bundleId=\(id)&country=\(country)") else { return }
    var message = local("Could not check for updates", "Не удалось проверить обновления", "Neizdevās pārbaudīt atjauninājumus")
    var storeURL: URL?
    do {
        let (data, response) = try await URLSession.shared.data(from: url)
        guard (response as? HTTPURLResponse)?.statusCode == 200 else { throw URLError(.badServerResponse) }
        let lookup = try JSONDecoder().decode(Lookup.self, from: data)
        if let app = lookup.results.first(where: { $0.bundleId == id }) {
            let current = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "0"
            if app.version.compare(current, options: .numeric) == .orderedDescending {
                storeURL = URL(string: "https://apps.apple.com/app/id\(app.trackId)")
                message = "WorkCalendar " + app.version
            } else {
                message = local("Up to date", "Установлена последняя версия", "Ir instalēta jaunākā versija")
            }
        } else {
            message = local("Unavailable in this App Store", "Приложение пока недоступно в этом регионе App Store", "Šajā App Store reģionā lietotne nav pieejama")
        }
    } catch {}
    guard var top = UIApplication.shared.connectedScenes.compactMap({ $0 as? UIWindowScene })
        .flatMap({ $0.windows }).first(where: { $0.isKeyWindow })?.rootViewController else { return }
    while let next = top.presentedViewController { top = next }
    let alert = UIAlertController(title: "WorkCalendar", message: message, preferredStyle: .alert)
    if let url = storeURL {
        alert.addAction(UIAlertAction(title: "App Store", style: .default) { _ in UIApplication.shared.open(url) })
    }
    alert.addAction(UIAlertAction(title: "OK", style: .cancel))
    top.present(alert, animated: true)
}
