/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { ResolveCheck } from './ResolveCheck';
import {
    ResolveCheckFromJSON,
    ResolveCheckFromJSONTyped,
    ResolveCheckToJSON,
    ResolveCheckToJSONTyped,
} from './ResolveCheck';

export interface ResolveBatchRequest {

    checks: Array<ResolveCheck>;

    subjectUserId: string;

    tenantCode: string;
}

export function instanceOfResolveBatchRequest(value: object): value is ResolveBatchRequest {
    const v = value as Record<string, unknown>;
    if (!('checks' in value) || v['checks'] === undefined) return false;
    if (!('subjectUserId' in value) || v['subjectUserId'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function ResolveBatchRequestFromJSON(json: any): ResolveBatchRequest {
    return ResolveBatchRequestFromJSONTyped(json, false);
}

export function ResolveBatchRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): ResolveBatchRequest {
    if (json == null) {
        return json;
    }
    return {

        'checks': ((json['checks'] as Array<any>).map(ResolveCheckFromJSON)),
        'subjectUserId': json['subjectUserId'],
        'tenantCode': json['tenantCode'],
    };
}

export function ResolveBatchRequestToJSON(json: any): ResolveBatchRequest {
    return ResolveBatchRequestToJSONTyped(json, false);
}

export function ResolveBatchRequestToJSONTyped(value?: ResolveBatchRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'checks': ((value['checks'] as Array<any>).map(ResolveCheckToJSON)),
        'subjectUserId': value['subjectUserId'],
        'tenantCode': value['tenantCode'],
    };
}
