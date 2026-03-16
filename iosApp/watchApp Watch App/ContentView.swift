import SwiftUI
import shared

struct ContentView: View {
    @StateObject private var motion = WatchMotionManager()
    @State private var debugEnabled = false
    
    // Shared components for local debug counting
    private let fakeSource = FakeMotionSource(amplitude: 5.0, base: 9.8, frequencyHz: 1.5, dtSeconds: 0.02)
    private let debugCounter = RepCounter(threshold: 12.0, hysteresis: 2.0, minIntervalMs: 400)
    
    @State private var fakeTimer: Timer?

    var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                VStack(spacing: 2) {
                    Text("Reps")
                        .font(.caption)
                        .foregroundColor(.secondary)
                    Text("\(motion.reps)")
                        .font(.system(size: 48, weight: .bold, design: .rounded))
                }
                
                Button(action: {
                    resetAll()
                }) {
                    Text("Reset")
                        .fontWeight(.semibold)
                }
                .buttonStyle(.borderedProminent)
                .tint(.blue)
                
                Divider()
                
                VStack(spacing: 4) {
                    Text("Debug")
                        .font(.caption2)
                        .foregroundColor(.secondary)
                    Toggle("", isOn: $debugEnabled)
                        .labelsHidden()
                        .toggleStyle(.switch)
                }
            }
            .padding()
        }
        .onAppear {
            startCorrectSource()
        }
        .onChange(of: debugEnabled) { newValue in
            startCorrectSource()
        }
    }
    
    private func startCorrectSource() {
        if debugEnabled {
            motion.stop()
            startFake()
        } else {
            stopFake()
            motion.start()
        }
    }

    private func startFake() {
        stopFake()
        debugCounter.reset()
        fakeTimer = Timer.scheduledTimer(withTimeInterval: 0.02, repeats: true) { _ in
            let sample = fakeSource.nextSample()
            let now = Int64(Date().timeIntervalSince1970 * 1000)
            let newReps = debugCounter.onSample(magnitude: sample, timestampMs: now)
            
            DispatchQueue.main.async {
                if newReps != motion.reps {
                    motion.reps = newReps
                    WatchRepSessionManager.shared.send(reps: newReps)
                }
            }
        }
    }

    private func stopFake() {
        fakeTimer?.invalidate()
        fakeTimer = nil
    }
    
    private func resetAll() {
        debugCounter.reset()
        motion.reset()
    }
}

#Preview {
    ContentView()
}
