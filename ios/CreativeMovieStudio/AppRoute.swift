import Foundation

/// Navigation routes for signed-out flows. Mirrors Routes in android/.../ui/navigation/AppNavigation.kt.
enum AppRoute: Hashable {
    case signIn
    case register
    case verify(email: String)
    case forgot
    case reset(email: String)
}
