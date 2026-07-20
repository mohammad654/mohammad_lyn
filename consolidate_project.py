import os

def should_ignore(path_str):
    """Check if path/file should be ignored."""
    ignore_patterns = [
        '.git', '.vscode', 'node_modules', '__pycache__', '.pytest_cache',
        '.idea', 'venv', 'env', '.env', 'target', 'dist', 'build',
        '.angular', '.next', 'coverage', '.nyc_output'
    ]
    
    ignore_extensions = [
        '.md', '.pyc', '.pyo', '.class', '.jar', '.war',
        '.jpg', '.jpeg', '.png', '.gif', '.ico', '.svg',
        '.pdf', '.zip', '.tar', '.gz', '.log', '.lock',
        '.exe', '.dll', '.so', '.dylib'
    ]
    
    return any(p in path_str for p in ignore_patterns) or \
           any(path_str.endswith(e) for e in ignore_extensions)

def get_tree(root, prefix="", is_last=True):
    """Generate directory tree structure."""
    structure = ""
    try:
        items = [i for i in sorted(os.listdir(root)) if not should_ignore(i)]
        for idx, item in enumerate(items):
            path = os.path.join(root, item)
            is_last_item = idx == len(items) - 1
            structure += f"{prefix}{'└── ' if is_last_item else '├── '}{item}\n"
            
            if os.path.isdir(path):
                structure += get_tree(path, prefix + ('    ' if is_last_item else '│   '), is_last_item)
    except PermissionError:
        pass
    return structure

def consolidate(root, output):
    """Consolidate project files into single output."""
    with open(output, 'w', encoding='utf-8') as out:
        out.write("=" * 80 + f"\nPROJECT: {os.path.basename(root)}\n" + "=" * 80 + "\n\n")
        out.write("STRUCTURE:\n" + "-" * 80 + "\n")
        out.write(f"{os.path.basename(root)}/\n{get_tree(root)}\n" + "=" * 80 + "\n\n")
        out.write("FILES:\n" + "=" * 80 + "\n")
        
        for dirpath, dirnames, filenames in os.walk(root):
            dirnames[:] = [d for d in dirnames if not should_ignore(d)]
            if should_ignore(dirpath):
                continue
            
            for file in sorted(filenames):
                if should_ignore(file):
                    continue
                
                path = os.path.join(dirpath, file)
                rel_path = os.path.relpath(path, root)
                
                out.write(f"\n{'-' * 80}\n{rel_path}\n{'-' * 80}\n")
                try:
                    with open(path, 'r', encoding='utf-8') as f:
                        out.write(f.read() + "\n")
                except:
                    out.write("[Unable to read file]\n")
        
        out.write(f"\n{'=' * 80}\nEND\n{'=' * 80}\n")

def main():
    root = input(f"Project path (default: {os.getcwd()}): ").strip() or os.getcwd()
    
    if not os.path.isdir(root):
        print("Invalid directory!")
        return
    
    output = input("Output file (default: consolidated.txt): ").strip() or "consolidated.txt"
    if not output.endswith('.txt'):
        output += '.txt'
    
    print(f"\nProcessing: {root} → {output}")
    
    try:
        consolidate(root, output)
        size = os.path.getsize(output)
        print(f"✓ Done! Size: {size:,} bytes ({size/1024:.1f} KB)")
    except Exception as e:
        print(f"✗ Error: {e}")

if __name__ == "__main__":
    main()