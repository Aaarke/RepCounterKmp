import Foundation
import WatchConnectivity
import Combine

final class WatchRepSessionManager: NSObject, ObservableObject, WCSessionDelegate {
    static let shared = WatchRepSessionManager()

    @Published var isReachable: Bool = false

    private override init() {
        super.init()
        if WCSession.isSupported() {
            let session = WCSession.default
            session.delegate = self
            session.activate()
        }
    }

    func session(_ session: WCSession, activationDidCompleteWith activationState: WCSessionActivationState, error: Error?) {}

    func sessionReachabilityDidChange(_ session: WCSession) {
        DispatchQueue.main.async {
            self.isReachable = session.isReachable
        }
    }

    func send(reps: Int32) {
        guard WCSession.default.isReachable else { return }
        WCSession.default.sendMessage(["reps": reps], replyHandler: nil, errorHandler: nil)
    }
}
