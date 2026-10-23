/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface DeprovisionReportRequest {

    detail?: string;

    source: string;

    status: string;
}

export function instanceOfDeprovisionReportRequest(value: object): value is DeprovisionReportRequest {
    const v = value as Record<string, unknown>;
    if (!('source' in value) || v['source'] === undefined) return false;
    if (!('status' in value) || v['status'] === undefined) return false;
    return true;
}

export function DeprovisionReportRequestFromJSON(json: any): DeprovisionReportRequest {
    return DeprovisionReportRequestFromJSONTyped(json, false);
}

export function DeprovisionReportRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): DeprovisionReportRequest {
    if (json == null) {
        return json;
    }
    return {

        'detail': json['detail'] == null ? undefined : json['detail'],
        'source': json['source'],
        'status': json['status'],
    };
}

export function DeprovisionReportRequestToJSON(json: any): DeprovisionReportRequest {
    return DeprovisionReportRequestToJSONTyped(json, false);
}

export function DeprovisionReportRequestToJSONTyped(value?: DeprovisionReportRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'detail': value['detail'],
        'source': value['source'],
        'status': value['status'],
    };
}
