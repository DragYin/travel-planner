#!/usr/bin/env bash
set -euo pipefail

family="${1:-}"
version="${2:-}"
case "$family" in
  iphone|ipad|iphone-duo) ;;
  *) echo 'Usage: select-ios-simulator.sh <iphone|ipad|iphone-duo> <iOS version>' >&2; exit 2 ;;
esac
if [[ ! "$version" =~ ^[0-9]+\.[0-9]+(\.[0-9]+)?$ ]]; then
  echo 'An iOS or iPadOS version is required.' >&2
  exit 2
fi

runtime_ios="com.apple.CoreSimulator.SimRuntime.iOS-${version//./-}"
runtime_ipad="com.apple.CoreSimulator.SimRuntime.iPadOS-${version//./-}"
inventory="$(xcrun simctl list -j)"

candidates="$(jq -r --arg family "$family" --arg ios "$runtime_ios" --arg ipad "$runtime_ipad" --arg version "$version" '
  def matching_model:
    if $family == "iphone-duo" then .name == "iPhone Duo"
    elif $family == "ipad" then (.name | startswith("iPad"))
    else (.name | startswith("iPhone")) and .name != "iPhone Duo"
    end;
  def priority($runtime): if $runtime == $ios then 0 else 1 end;

  # Xcode can install a separate iOS runtime with an iPhone hardware identifier suffix for Duo.
  def matching_runtime:
    .isAvailable and (
      .identifier == $ios
      or ($family == "ipad" and .identifier == $ipad)
      or ($family == "iphone-duo" and .version == $version and (
        .identifier | startswith($ios + "-") and (ltrimstr($ios + "-") | test("^iPhone[0-9]+-[0-9]+$"))
      ))
    );

  . as $inventory
  | [.runtimes[] | select(matching_runtime)] as $runtimes
  | [.devicetypes[] | select(matching_model) | {name, identifier}] as $models
  | [
      $runtimes[] as $runtime
      | ($runtime.supportedDeviceTypes // []) as $supported
      | $models[] as $model
      | [
          $inventory.devices[$runtime.identifier][]?
          | select(.isAvailable and .deviceTypeIdentifier == $model.identifier)
        ] | sort_by(.udid) | first as $device
      | select($device != null or ($supported | length) == 0 or any($supported[]; .identifier == $model.identifier))
      | {runtime: $runtime.identifier, name: $model.name, type: $model.identifier, udid: ($device.udid // "-")}
    ]
  | sort_by((.udid == "-"), priority(.runtime), .name, .udid)
  | .[] | [.udid, .name, .type, .runtime] | @tsv
' <<< "$inventory")"

udid=''
if [[ -n "$candidates" ]]; then
  while IFS=$'\t' read -r existing_udid model type runtime; do
    if [[ "$existing_udid" != '-' ]]; then
      udid="$existing_udid"
      break
    fi
    echo "Creating simulator for $model on $runtime" >&2
    if udid="$(xcrun simctl create "Travel Planner $model" "$type" "$runtime")"; then
      break
    fi
    udid=''
  done <<< "$candidates"
fi

if [[ ! "$udid" =~ ^[[:xdigit:]]{8}(-[[:xdigit:]]{4}){3}-[[:xdigit:]]{12}$ ]]; then
  echo "::error::No compatible simulator found for $family on runtime $version" >&2
  xcrun simctl list runtimes available >&2
  xcrun simctl list devices available >&2
  exit 1
fi

echo "Selected $model ($type) on $runtime" >&2
printf 'udid=%s\ndevice_name=%s\ndevice_type=%s\nruntime=%s\n' "$udid" "$model" "$type" "$runtime"
