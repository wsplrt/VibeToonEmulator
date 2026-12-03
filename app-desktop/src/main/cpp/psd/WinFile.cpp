// Desktop replacement for AndroidFile.cpp — uses std::fstream + Win32 file API.
// Translates Android AssetManager / ParcelFileDescriptor -> CreateFileW / std::ifstream
#include <fstream>
#include <windows.h>
#include "Log.h"

// Same interface as AndroidFile.h but backed by Win32
class WinFile {
    std::ifstream in;
public:
    bool open(const char* path){ in.open(path, std::ios::binary); return in.is_open(); }
    size_t read(void* buf, size_t n){ in.read((char*)buf, n); return in.gcount(); }
    bool seek(size_t pos){ in.seekg(pos); return !!in; }
    size_t tell(){ return in.tellg(); }
    void close(){ in.close(); }
};
