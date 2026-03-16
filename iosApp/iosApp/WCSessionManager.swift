import Foundation
import WatchConnectivity
import Combine
import shared // Updated from iosAppShared

final class RepSessionManager: NSObject, ObservableObject, WCSessionDelegate {
    static let shared = RepSessionManager()

    @Published var reps: Int = 0
    @Published var isConnected: Bool = false
    @Published var isDebugEnabled: Bool = false

    private let repCounter = RepCounter(threshold: 12.0, hysteresis: 2.0, minIntervalMs: 400)
    private var fakeSource: FakeMotionSource?
    private var timer: Timer?

    private override init() {
        super.init()
        if WCSession.isSupported() {
            let session = WCSession.default
            session.delegate = self
            session.activate()
        }
    }

    func toggleDebug(_ enabled: Bool) {
        isDebugEnabled = enabled
        if enabled {
            startFakeMotion()
        } else {
            stopFakeMotion()
        }
    }

    private func startFakeMotion() {
        stopFakeMotion()
        fakeSource = FakeMotionSource(amplitude: 5.0, base: 9.8, frequencyHz: 1.5, dtSeconds: 0.02)
        timer = Timer.scheduledTimer(withTimeInterval: 0.02, repeats: true) { [weak self] _ in
            guard let self = self, let source = self.fakeSource else { return }
            let sample = source.nextSample()
            let newReps = self.repCounter.onSample(magnitude: Float(sample), timestampMs: Int64(Date().timeIntervalSince1970 * 1000))
            DispatchQueue.main.async {
                self.reps = Int(newReps)
            }
        }
    }

    private func stopFakeMotion() {
        timer?.invalidate()
        timer = nil
        fakeSource = nil
    }

    func reset() {
        repCounter.reset()
        reps = 0
    }

    // MARK: - WCSessionDelegate
    func session(_ session: WCSession, activationDidCompleteWith activationState: WCSessionActivationState, error: Error?) {
        DispatchQueue.main.async {
            self.isConnected = (activationState == .activated)
        }
    }

    func sessionDidBecomeInactive(_ session: WCSession) {}
    func sessionDidDeactivate(_ session: WCSession) {}

    func session(_ session: WCSession, didReceiveMessage message: [String : Any]) {
        if !isDebugEnabled, let reps = message["reps"] as? Int {
            DispatchQueue.main.async {
                self.reps = reps
                self.isConnected = true
            }
        }
    }
}
