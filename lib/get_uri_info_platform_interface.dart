import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'get_uri_info_method_channel.dart';

abstract class GetUriInfoPlatform extends PlatformInterface {
  /// Constructs a GetUriInfoPlatform.
  GetUriInfoPlatform() : super(token: _token);

  static final Object _token = Object();

  static GetUriInfoPlatform _instance = MethodChannelGetUriInfo();

  /// The default instance of [GetUriInfoPlatform] to use.
  ///
  /// Defaults to [MethodChannelGetUriInfo].
  static GetUriInfoPlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [GetUriInfoPlatform] when
  /// they register themselves.
  static set instance(GetUriInfoPlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  /// uri 要获取的
  /// targetPath 如果不为空，会把uri复制一个到targetPath指定的目录
  /// 如果文件已经在里面直接返回数据
  Future<Map<dynamic, dynamic>?> getUriInfo({required String uri, String? targetPath}) {
    throw UnimplementedError('UriInfo() has not been implemented.');
  }
}
