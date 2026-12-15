# Build the sensor nodes from qrb_qcnodes as part of qcnode, so that they are
# linked into libQCNode.so and registered with QCNodeFactory.
#
# The header-only qrb_contracts (extra buffer descriptors) is fetched here too
# instead of being a separate recipe: its headers include qcnode headers, so a
# qrb-contracts recipe depending on qcnode while qcnode depends on it would be a
# circular dependency. Its protobuf part (QRB_CONTRACTS_BUILD_PROTO, OFF by default)
# is not built here, it is the separate recipe qrb-contracts-proto.
#
# The HCM IPC Adapter Node of qrb_ros_adapter is a QCNode as well, so it is
# built into libQCNode.so the same way, and its SampleIpcAdapter into the
# QCNode sample application (qcrun QCNodeSampleApp -t IpcAdapter). The rest of
# qrb_ros_adapter (IPC runtime, ROS IPC Bridge) stays in separate recipes.
#
# The RealSense node of qrb_qcnodes links librealsense2 (the librealsense2 recipe of
# recipes/realsense2-camera, the same library the realsense2-camera ROS node uses).
#
# The IMU node of qrb_qcnodes reads an Xsens MTi through the Xsens Device API (xspublic),
# which it builds from the sources of the xsens_mti_ros2_driver (the revision of the
# xsens-mti-ros2-driver recipe): they are fetched here as well, and XSPUBLIC_ROOT points at
# their lib/xspublic. IMU VALIDATION: qrb_qcnodes comes from the fork branch with the IMU node.
#
# qcnode itself is not patched: qrb_qcnodes.cmake is injected through
# CMAKE_PROJECT_qcnode_INCLUDE and adds the node directories from the
# qrb_qcnodes and qrb_ros_adapter checkouts to the qcnode build.

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += "\
    git://github.com/qualcomm-qrb-ros/qrb_qcnodes.git;protocol=https;branch=main;name=qrb-qcnodes;destsuffix=qrb_qcnodes \
    git://github.com/qualcomm-qrb-ros/qrb_contracts.git;protocol=https;branch=main;name=qrb-contracts;destsuffix=qrb_contracts \
    git://github.com/qualcomm-qrb-ros/qrb_ros_adapter.git;protocol=https;branch=main;name=qrb-ros-adapter;destsuffix=qrb_ros_adapter \
    git://github.com/xsenssupport/Xsens_MTi_ROS_Driver_and_Ntrip_Client.git;protocol=https;branch=ros2;name=xsens-mti;destsuffix=xsens_mti_ros2_driver \
    file://0001-fix-extend-node-and-buffer-ID.patch \
    file://qrb_qcnodes.cmake \
"
# qcnode already fetches one git repo (the unnamed one, whose name is "default"),
# so with the repos below there are several SCMs and bitbake requires
# SRCREV_FORMAT to say how their revisions are combined.
SRCREV_FORMAT = "default_qrb-qcnodes_qrb-contracts_qrb-ros-adapter_xsens-mti"

SRCREV_qrb-qcnodes = "63a26530c1ffae2168ac8f36b39ccc60b1895c52"
SRCREV_qrb-contracts = "d845b6bd5613dc8ccefef51b3bb24426dc11516d"
# The IPC Adapter Node needs the IPC runtime of the same version: keep this the
# SRCREV of the qrb-ros-adapter recipes.
SRCREV_qrb-ros-adapter = "55bc967a1aea9f2459cbc0b63f58b5a6fbf32bcb"
# The revision of the xsens-mti-ros2-driver recipe (recipes/xsens-mti-ros2-driver).
SRCREV_xsens-mti = "d6b87ecf63297b814a4084b95a7b5daf0713be62"

# The IPC Adapter Node links the IPC runtime of qrb_ros_adapter (and through it
# protobuf and qrb_contracts_proto) into libQCNode.so.
DEPENDS += "qrb-ros-adapter-runtime protobuf nlohmann-json"

# The RealSense node of qrb_qcnodes builds against the headers and the library of the
# librealsense2 recipe (recipes/realsense2-camera), and links it into libQCNode.so.
DEPENDS += "librealsense2"

# RobotBase node dependencies
DEPENDS += "ugv-sdk"

# Lidar node dependencies
DEPENDS += "livox-sdk2"
RDEPENDS:${PN} += "livox-sdk2"

# MID-360 config of the Lidar node
LIVOX_ROS_DRIVER2_CONFIG_REV = "21445540f0d100dc86a7e6df312dd70bbdb4afdf"
SRC_URI += "https://raw.githubusercontent.com/Livox-SDK/livox_ros_driver2/${LIVOX_ROS_DRIVER2_CONFIG_REV}/config/MID360_config.json;name=livox-mid360-config;downloadfilename=livox_ros_driver2-${LIVOX_ROS_DRIVER2_CONFIG_REV}-MID360_config.json"
SRC_URI[livox-mid360-config.sha256sum] = "6eba01156ce604a5a5aab8b102179d21ba0729aa4652cd9b0d2ad2a6afd7ca4d"

do_install:append() {
    install -D -m 0644 ${UNPACKDIR}/livox_ros_driver2-${LIVOX_ROS_DRIVER2_CONFIG_REV}-MID360_config.json \
        ${D}${sysconfdir}/livox/MID360_config.json
}
FILES:${PN} += "${sysconfdir}/livox/MID360_config.json"
CONFFILES:${PN} += "${sysconfdir}/livox/MID360_config.json"

EXTRA_OECMAKE += "\
    -DCMAKE_PROJECT_qcnode_INCLUDE=${UNPACKDIR}/qrb_qcnodes.cmake \
    -DQRB_QCNODES_SOURCE_DIR=${UNPACKDIR}/qrb_qcnodes \
    -DQRB_CONTRACTS_SOURCE_DIR=${UNPACKDIR}/qrb_contracts \
    -DQRB_ROS_ADAPTER_SOURCE_DIR=${UNPACKDIR}/qrb_ros_adapter \
    -DXSPUBLIC_ROOT=${UNPACKDIR}/xsens_mti_ros2_driver/src/xsens_mti_ros2_driver/lib/xspublic \
"

# Re-run configure when the injected hook or the node sources change.
do_configure[file-checksums] += "${THISDIR}/files/qrb_qcnodes.cmake:True"

# Build the QNN node of qcnode against the QNN SDK headers staged by qairt-sdk.
# qcnode only builds it when QNN_SDK_ROOT is set, which it leaves empty.
# libQCNode.so does not link any QNN library (the QNN backend and QnnSystem
# libraries are loaded at runtime), so qairt-sdk is only a build-time
# dependency and is not pulled into the image: the QNN SDK can be installed
# by the image or deployed to the target at runtime.
#   QCNODE_QNN = "0"    build qcnode without the QNN node
QCNODE_QNN ?= "1"
QCNODE_QNN_SDK = "${WORKDIR}/qnn-sdk"
QNN_SDK_ROOT = "${@'${QCNODE_QNN_SDK}' if d.getVar('QCNODE_QNN') == '1' else ''}"
DEPENDS += "${@'qairt-sdk' if d.getVar('QCNODE_QNN') == '1' else ''}"

# Lay out the staged qairt-sdk headers the way qcnode's CMake expects a QNN
# SDK root: include/QNN and examples/QNN/SampleApp/SampleApp/src.
do_configure:prepend() {
    if [ "${QCNODE_QNN}" = "1" ]; then
        rm -rf ${QCNODE_QNN_SDK}
        install -d ${QCNODE_QNN_SDK}/include ${QCNODE_QNN_SDK}/examples/QNN/SampleApp
        ln -s ${STAGING_INCDIR}/QNN ${QCNODE_QNN_SDK}/include/QNN
        ln -s ${STAGING_INCDIR}/qairt-sdk/examples/QNN/SampleApp/SampleApp \
            ${QCNODE_QNN_SDK}/examples/QNN/SampleApp/SampleApp
    fi
}
