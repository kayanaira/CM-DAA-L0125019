def interpolation_search(A, K):
    i, j = 0, len(A) - 1
    probes = 0
    while i <= j and A[i] <= K <= A[j]:
        if A[i] == A[j]:
            probes += 1
            return (i, probes) if A[i] == K else (-1, probes)
        mid = i + ((j - i) * (K - A[i])) // (A[j] - A[i])
        probes += 1
        if A[mid] == K:
            return mid, probes
        elif A[mid] < K:
            i = mid + 1
        else:
            j = mid - 1
    return -1, probes


if __name__ == "__main__":
    P = [12, 19, 27, 33, 41, 48, 56, 62, 70, 77, 85, 93]
    Q = [2, 3, 5, 6, 8, 9, 11, 12, 14, 15, 17, 2048]

    idx_p, probe_p = interpolation_search(P, 70)
    print(f"K_P = 70 pada P -> idx (1-based): {idx_p + 1 if idx_p != -1 else -1}, probe: {probe_p}")

    idx_q, probe_q = interpolation_search(Q, 14)
    print(f"K_Q = 14 pada Q -> idx (1-based): {idx_q + 1 if idx_q != -1 else -1}, probe: {probe_q}")

    idx_not1, probe_not1 = interpolation_search(P, 50)
    print(f"K = 50 pada P   -> idx: {idx_not1}, probe: {probe_not1}")

    idx_not2, probe_not2 = interpolation_search(P, 200)
    print(f"K = 200 pada P  -> idx: {idx_not2}, probe: {probe_not2}")