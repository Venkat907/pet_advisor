import os
import sys
from collections import Counter

# Try importing Pillow
try:
    from PIL import Image
except ImportError:
    print("Pillow package is missing. Installing Pillow...")
    import subprocess
    subprocess.check_call([sys.executable, "-m", "pip", "install", "pillow"])
    from PIL import Image

def verify_dataset(dataset_dir="animals_10_dataset"):
    abs_dataset_dir = os.path.abspath(dataset_dir)
    print("=" * 70)
    print(f"VERIFYING ANIMALS-10 DATASET IN: {abs_dataset_dir}")
    print("=" * 70)
    print("Note: This script ONLY reads files and WILL NOT modify or delete anything.\n")

    if not os.path.exists(abs_dataset_dir):
        print(f"Error: Directory '{abs_dataset_dir}' does not exist.")
        return

    # Find class folders
    class_folders = [
        d for d in sorted(os.listdir(abs_dataset_dir))
        if os.path.isdir(os.path.join(abs_dataset_dir, d))
    ]

    if not class_folders:
        print("No class directories found in dataset folder.")
        return

    total_valid = 0
    total_corrupted = 0
    total_files_scanned = 0

    class_summaries = []

    for class_name in class_folders:
        class_dir = os.path.join(abs_dataset_dir, class_name)
        valid_count = 0
        corrupted_count = 0
        corrupted_files = []
        formats = Counter()
        sizes = Counter()
        min_dim = (float('inf'), float('inf'))
        max_dim = (0, 0)

        all_files = [f for f in os.listdir(class_dir) if os.path.isfile(os.path.join(class_dir, f))]

        for fname in all_files:
            total_files_scanned += 1
            fpath = os.path.join(class_dir, fname)

            try:
                with Image.open(fpath) as img:
                    # Verify integrity
                    img.verify()

                # Re-open for format & size because verify() modifies state
                with Image.open(fpath) as img:
                    fmt = img.format
                    w, h = img.size

                    formats[fmt] += 1
                    sizes[(w, h)] += 1
                    min_dim = (min(min_dim[0], w), min(min_dim[1], h))
                    max_dim = (max(max_dim[0], w), max(max_dim[1], h))
                    valid_count += 1

            except Exception as e:
                corrupted_count += 1
                corrupted_files.append((fname, str(e)))

        total_valid += valid_count
        total_corrupted += corrupted_count

        # Top 3 most common image resolutions
        common_sizes = sizes.most_common(3)
        common_sizes_str = ", ".join([f"{w}x{h} ({cnt})" for (w, h), cnt in common_sizes]) if common_sizes else "N/A"
        formats_str = ", ".join([f"{fmt}: {cnt}" for fmt, cnt in formats.items()]) if formats else "N/A"

        class_summaries.append({
            "class": class_name,
            "total_files": len(all_files),
            "valid": valid_count,
            "corrupted": corrupted_count,
            "corrupted_files": corrupted_files,
            "formats": formats_str,
            "common_sizes": common_sizes_str,
            "min_dim": f"{min_dim[0]}x{min_dim[1]}" if valid_count > 0 else "N/A",
            "max_dim": f"{max_dim[0]}x{max_dim[1]}" if valid_count > 0 else "N/A"
        })

    # Display per-class results
    header = f"{'Class Name':<12} | {'Valid':<7} | {'Corrupted':<9} | {'Formats':<14} | {'Min Resolution':<14} | {'Max Resolution':<14}"
    print(header)
    print("-" * len(header))

    for s in class_summaries:
        print(f"{s['class']:<12} | {s['valid']:<7} | {s['corrupted']:<9} | {s['formats']:<14} | {s['min_dim']:<14} | {s['max_dim']:<14}")

    print("\n" + "=" * 70)
    print("OVERALL SUMMARY")
    print("=" * 70)
    print(f"Total Folders Checked : {len(class_folders)}")
    print(f"Total Files Scanned   : {total_files_scanned}")
    print(f"Total Valid Images    : {total_valid}")
    print(f"Total Corrupted Images: {total_corrupted}")

    if total_corrupted > 0:
        print("\nCorrupted / Unreadable File Details:")
        for s in class_summaries:
            if s['corrupted'] > 0:
                print(f"\n  Folder: {s['class']}")
                for fname, err in s['corrupted_files']:
                    print(f"    - {fname}: {err}")
    else:
        print("\nSUCCESS: All images were opened and verified with 0 corruption errors!")

    print("\nTop Common Image Sizes per Class:")
    for s in class_summaries:
        print(f"  - {s['class']:<10}: {s['common_sizes']}")

if __name__ == "__main__":
    verify_dataset()
