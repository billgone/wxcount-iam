/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ApproveRequest {

    processedByAdminId?: number;
}

export function instanceOfApproveRequest(value: object): value is ApproveRequest {
    const v = value as Record<string, unknown>;
    return true;
}

export function ApproveRequestFromJSON(json: any): ApproveRequest {
    return ApproveRequestFromJSONTyped(json, false);
}

export function ApproveRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): ApproveRequest {
    if (json == null) {
        return json;
    }
    return {

        'processedByAdminId': json['processedByAdminId'] == null ? undefined : json['processedByAdminId'],
    };
}

export function ApproveRequestToJSON(json: any): ApproveRequest {
    return ApproveRequestToJSONTyped(json, false);
}

export function ApproveRequestToJSONTyped(value?: ApproveRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'processedByAdminId': value['processedByAdminId'],
    };
}
