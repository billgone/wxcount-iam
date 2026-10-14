/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface RejectRequest {

    processedByAdminId?: number;

    reason?: string;
}

export function instanceOfRejectRequest(value: object): value is RejectRequest {
    const v = value as Record<string, unknown>;
    return true;
}

export function RejectRequestFromJSON(json: any): RejectRequest {
    return RejectRequestFromJSONTyped(json, false);
}

export function RejectRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): RejectRequest {
    if (json == null) {
        return json;
    }
    return {

        'processedByAdminId': json['processedByAdminId'] == null ? undefined : json['processedByAdminId'],
        'reason': json['reason'] == null ? undefined : json['reason'],
    };
}

export function RejectRequestToJSON(json: any): RejectRequest {
    return RejectRequestToJSONTyped(json, false);
}

export function RejectRequestToJSONTyped(value?: RejectRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'processedByAdminId': value['processedByAdminId'],
        'reason': value['reason'],
    };
}
