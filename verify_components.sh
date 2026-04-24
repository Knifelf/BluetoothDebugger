#!/bin/bash

echo "═══════════════════════════════════════════════════════════════"
echo "COMPONENT VERIFICATION CHECKLIST"
echo "═══════════════════════════════════════════════════════════════"

COMPONENTS_FILE="app/src/main/java/club/knifelf/bluetooth/debuger/ui/components/CommonComponents.kt"
TYPE_FILE="app/src/main/java/club/knifelf/bluetooth/debuger/ui/theme/Type.kt"
DIMENSION_FILE="app/src/main/java/club/knifelf/bluetooth/debuger/ui/theme/Dimension.kt"

echo ""
echo "1. DeviceListItem Component"
if grep -q "fun DeviceListItem" "$COMPONENTS_FILE"; then
  echo "   ✅ Function defined"
else
  echo "   ❌ Function NOT found"
fi

if grep -q "device: AdvertisementData" "$COMPONENTS_FILE"; then
  echo "   ✅ AdvertisementData parameter"
else
  echo "   ❌ AdvertisementData parameter NOT found"
fi

if grep -q "onDeviceClick: (String, String?)" "$COMPONENTS_FILE"; then
  echo "   ✅ Click callback signature"
else
  echo "   ❌ Click callback NOT found"
fi

if grep -q "heightDeviceItem" "$COMPONENTS_FILE"; then
  echo "   ✅ Height dimension used"
else
  echo "   ❌ Height dimension NOT found"
fi

echo ""
echo "2. RssiIndicator Component"
if grep -q "fun RssiIndicator" "$COMPONENTS_FILE"; then
  echo "   ✅ Function defined"
else
  echo "   ❌ Function NOT found"
fi

if grep -q "rssiToBars" "$COMPONENTS_FILE"; then
  echo "   ✅ Bar conversion function"
else
  echo "   ❌ Bar conversion NOT found"
fi

if grep -q "rssiToColor" "$COMPONENTS_FILE"; then
  echo "   ✅ Color mapping function"
else
  echo "   ❌ Color mapping NOT found"
fi

if grep -q "repeat(5)" "$COMPONENTS_FILE"; then
  echo "   ✅ 5-bar system implemented"
else
  echo "   ❌ 5-bar system NOT found"
fi

echo ""
echo "3. DeviceList Container"
if grep -q "fun DeviceList" "$COMPONENTS_FILE"; then
  echo "   ✅ Function defined"
else
  echo "   ❌ Function NOT found"
fi

if grep -q "LazyColumn" "$COMPONENTS_FILE"; then
  echo "   ✅ LazyColumn for scrolling"
else
  echo "   ❌ LazyColumn NOT found"
fi

if grep -q "connectedDeviceAddress" "$COMPONENTS_FILE"; then
  echo "   ✅ Connected device support"
else
  echo "   ❌ Connected device support NOT found"
fi

echo ""
echo "4. Utility Functions"
if grep -q "private fun formatMacAddress" "$COMPONENTS_FILE"; then
  echo "   ✅ MAC format function"
else
  echo "   ❌ MAC format function NOT found"
fi

echo ""
echo "5. Design System Extensions"
if grep -q "val titleMedium = Typography.titleMedium" "$TYPE_FILE"; then
  echo "   ✅ BleTypography extended with titleMedium"
else
  echo "   ❌ titleMedium NOT found"
fi

if grep -q "val heightDeviceItem" "$DIMENSION_FILE"; then
  echo "   ✅ heightDeviceItem dimension"
else
  echo "   ❌ heightDeviceItem NOT found"
fi

if grep -q "val DimensionValues = object" "$DIMENSION_FILE"; then
  echo "   ✅ DimensionValues object created"
else
  echo "   ❌ DimensionValues object NOT found"
fi

echo ""
echo "═══════════════════════════════════════════════════════════════"
