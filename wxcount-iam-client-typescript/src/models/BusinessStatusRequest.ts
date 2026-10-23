/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface BusinessStatusRequest {

    currentStep?: number;

    detail?: string;

    status: string;
}

export function instanceOfBusinessStatusRequest(value: object): value is BusinessStatusRequest {
    const v = value as Record<string, unknown>;
    if (!('status' in value) || v['status'] === undefined) return false;
    return true;
}

export function BusinessStatusRequestFromJSON(json: any): BusinessStatusRequest {
    return BusinessStatusRequestFromJSONTyped(json, false);
}

export function BusinessStatusRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): BusinessStatusRequest {
    if (json == null) {
        return json;
    }
    return {

        'currentStep': json['currentStep'] == null ? undefined : json['currentStep'],
        'detail': json['detail'] == null ? undefined : json['detail'],
        'status': json['status'],
    };
}

export function BusinessStatusRequestToJSON(json: any): BusinessStatusRequest {
    return BusinessStatusRequestToJSONTyped(json, false);
}

export function BusinessStatusRequestToJSONTyped(value?: BusinessStatusRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'currentStep': value['currentStep'],
        'detail': value['detail'],
        'status': value['status'],
    };
}
