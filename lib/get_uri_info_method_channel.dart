import 'dart:collection';

import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'get_uri_info_platform_interface.dart';

/// An implementation of [GetUriInfoPlatform] that uses method channels.
class MethodChannelGetUriInfo extends GetUriInfoPlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('get_uri_info');

  @override
  Future<Map<dynamic, dynamic>?> getUriInfo(
      {required String uri, String? targetPath}) async {
    var map = HashMap<String, String?>();
    map["uri"] = uri;
    map["targetPath"] = targetPath;

    final version = await methodChannel.invokeMethod<Map<dynamic, dynamic>>(
        'getUriInfo', map);
    return version;
  }
}
