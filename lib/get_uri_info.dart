import 'FileInfo.dart';
import 'get_uri_info_platform_interface.dart';

class GetUriInfo {
  Future<FileInfo?> getUriInfo(
      {required String uri, String? targetPath}) async {
    var uriInfo = await GetUriInfoPlatform.instance
        .getUriInfo(uri: uri, targetPath: targetPath);
    return FileInfo.fromJson(uriInfo);
  }
}
