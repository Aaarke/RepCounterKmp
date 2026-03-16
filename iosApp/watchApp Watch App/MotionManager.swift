import Foundation
import CoreMotion
import SwiftUI
import Combine
import shared

class WatchMotionManager: ObservableObject {
    private let motionManager = CMMotionManager()
    private let counter = RepCounter(threshold: 12.0, hysteresis: 2.0, minIntervalMs: 400)

    @Published var reps: Int32 = 0

    func start() {
        guard motionManager.isAccelerometerAvailable else { return }
        motionManager.accelerometerUpdateInterval = 1.0 / 50.0
        motionManager.startAccelerometerUpdates(to: .main) { [weak self] data, _ in
            guard let self = self, let data = data else { return }
            
            // Convert G to m/s^2 (approximately 9.8)
            let x = data.acceleration.x * 9.8
            let y = data.acceleration.y * 9.8
            let z = data.acceleration.z * 9.8
            let magnitude = Float(sqrt(x * x + y * y + z * z))
            
            let now = Int64(Date().timeIntervalSince1970 * 1000)
            let newReps = self.counter.onSample(magnitude: magnitude, timestampMs: now)
            
            if newReps != self.reps {
                DispatchQueue.main.async {
                    self.reps = newReps
                    // Send to phone immediately
                    WatchRepSessionManager.shared.send(reps: newReps)
                }
            }
        }
    }

    func stop() {
        motionManager.stopAccelerometerUpdates()
    }
    
    func reset() {
        counter.reset()
        reps = 0
        WatchRepSessionManager.shared.send(reps: 0)
    }
}
