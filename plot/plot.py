import pandas as pd
import matplotlib.pyplot as plt

# Load the results
df = pd.read_csv("data/results.csv")
# Plot both curves
plt.figure(figsize=(8, 5))
plt.plot(df['n'], df['DivideConquer(ms)'], marker='o', label='Divide & Conquer (O(n log n))')
plt.plot(df['n'], df['BruteForce(ms)'], marker='o', label='Brute Force (O(n²))')

# Labels and title
plt.xlabel('Number of Points (n)')
plt.ylabel('Runtime (ms)')
plt.title('Runtime Comparison: Divide & Conquer vs Brute Force')
plt.legend()
plt.grid(True)
plt.tight_layout()

# Save and show
plt.savefig('plot/divide_runtime.png', dpi=300)
plt.show()
