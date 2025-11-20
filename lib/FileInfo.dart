class FileInfo {
  FileInfo({
    this.filename,
    this.size,
    this.copyToPath,
  });

  FileInfo.fromJson(dynamic json) {
    filename = json['filename'];
    size = json['size'];
    copyToPath = json['copyToPath'];
  }

  String? filename;
  num? size;
  String? copyToPath;

  FileInfo copyWith({
    String? filename,
    num? size,
    String? copyToPath,
  }) =>
      FileInfo(
        filename: filename ?? this.filename,
        size: size ?? this.size,
        copyToPath: copyToPath ?? this.copyToPath,
      );

  Map<String, dynamic> toJson() {
    final map = <String, dynamic>{};
    map['filename'] = filename;
    map['size'] = size;
    map['copyToPath'] = copyToPath;
    return map;
  }

  @override
  String toString() {
    return 'FileInfo{filename: $filename, size: $size, copyToPath: $copyToPath}';
  }
}
