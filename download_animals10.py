import os
import sys

def main():
    try:
        from datasets import load_dataset
    except ImportError:
        print("The 'datasets' package is required. Installing required dependencies...")
        os.system(f"{sys.executable} -m pip install datasets pillow huggingface_hub")
        import site
        import importlib
        user_site = site.getusersitepackages()
        if user_site not in sys.path:
            sys.path.insert(0, user_site)
        importlib.invalidate_caches()
        from datasets import load_dataset

    from PIL import Image

    dataset_name = "Rapidata/Animals-10"
    output_dir = os.path.abspath("./animals_10_dataset")
    
    print(f"--> Downloading '{dataset_name}' from Hugging Face...")
    try:
        dataset = load_dataset(dataset_name)
    except Exception as e:
        print(f"Error loading dataset with default settings: {e}")
        print("Attempting fallback download...")
        dataset = load_dataset(dataset_name, trust_remote_code=True)

    print(f"--> Dataset loaded successfully. Extracting images into: {output_dir}")

    total_count = 0
    for split_name in dataset.keys():
        print(f"\nProcessing split '{split_name}' ({len(dataset[split_name])} items)...")
        split_data = dataset[split_name]
        
        # Determine if label feature has int2str mapping
        label_feature = split_data.features.get("label") if hasattr(split_data, "features") else None

        for idx, item in enumerate(split_data):
            img = item.get("image")
            raw_label = item.get("label")

            # Resolve label name
            if label_feature and hasattr(label_feature, "int2str") and isinstance(raw_label, int):
                label_name = label_feature.int2str(raw_label)
            elif isinstance(raw_label, str):
                label_name = raw_label
            else:
                label_name = str(raw_label)

            # Create class directory
            clean_label = str(label_name).strip().replace(" ", "_").lower()
            class_dir = os.path.join(output_dir, clean_label)
            os.makedirs(class_dir, exist_ok=True)

            # Save image file
            if img is not None:
                if isinstance(img, Image.Image):
                    image_obj = img
                else:
                    # In case img is file path or bytes
                    image_obj = Image.open(img)

                if image_obj.mode != "RGB":
                    image_obj = image_obj.convert("RGB")

                filename = f"{split_name}_{idx:06d}.jpg"
                filepath = os.path.join(class_dir, filename)
                image_obj.save(filepath, "JPEG")
                total_count += 1

            if (idx + 1) % 500 == 0 or (idx + 1) == len(split_data):
                print(f"  - Extracted {idx + 1}/{len(split_data)} images for split '{split_name}'")

    print(f"\n[SUCCESS] Extraction complete! {total_count} total images saved to:\n  {output_dir}")

if __name__ == "__main__":
    main()
