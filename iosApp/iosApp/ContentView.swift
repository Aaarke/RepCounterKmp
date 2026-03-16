import SwiftUI

struct ContentView: View {
    @ObservedObject private var session = RepSessionManager.shared

    var body: some View {
        VStack(spacing: 24) {
            Text("Reps")
                .font(.headline)
                .foregroundColor(.gray)
            
            Text("\(session.reps)")
                .font(.system(size: 80, weight: .bold, design: .rounded))
            
            VStack(spacing: 8) {
                Text(session.isConnected ? "Watch connected" : "Waiting for watch…")
                    .font(.subheadline)
                    .foregroundColor(session.isConnected ? .green : .orange)
                
                if session.isDebugEnabled {
                    Text("Debug Mode Active")
                        .font(.caption)
                        .foregroundColor(.blue)
                        .fontWeight(.bold)
                }
            }
            
            Button(action: {
                session.reset()
            }) {
                Text("Reset")
                    .fontWeight(.bold)
                    .padding()
                    .frame(width: 140)
                    .background(Color.blue)
                    .foregroundColor(.white)
                    .cornerRadius(12)
            }
            .padding(.top, 10)
            
            VStack(alignment: .center, spacing: 10) {
                Text("Debug (fake reps locally)")
                    .font(.caption)
                    .foregroundColor(.secondary)
                
                Toggle("", isOn: Binding(
                    get: { session.isDebugEnabled },
                    set: { session.toggleDebug($0) }
                ))
                .labelsHidden()
            }
            .padding(.top, 30)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(Color(.systemBackground))
    }
}

#Preview {
    ContentView()
}
